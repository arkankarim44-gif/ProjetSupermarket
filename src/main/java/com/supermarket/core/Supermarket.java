package com.supermarket.core;

import com.supermarket.delivery.DeliveryCalculator;
import com.supermarket.delivery.DeliveryRequest;
import com.supermarket.discount.DiscountPlan;
import com.supermarket.discount.NormalPlan;
import com.supermarket.discount.PlatinumPlan;
import com.supermarket.discount.PrimePlan;
import com.supermarket.inventory.Inventory;
import com.supermarket.inventory.ManagerObserver;
import com.supermarket.model.*;
import com.supermarket.payment.BankCard;
import com.supermarket.payment.POS;
import com.supermarket.payment.PaymentResult;
import com.supermarket.payment.TAS;
import com.supermarket.pricing.PercentagePolicy;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Classe centrale du système de caisse de supermarché (pattern Façade).
 * 
 * Voir le rapport pour la justification des décisions de design.
 */
public class Supermarket {

    // ====== ÉTAT INTERNE ======
    private Map<String, Item> catalog;
    private Map<String, Category> categories;
    private Map<String, User> users;
    private Map<String, DiscountPlan> availablePlans;
    private User currentUser;
    private Inventory inventory;
    private TAS tas;
    private POS pos;
    private DeliveryCalculator deliveryCalculator;
    private CheckoutSession currentSession;
    private Map<String, DeliveryRequest> pendingDeliveries;
    private double totalRevenue;

    public Supermarket() {
        this.catalog = new HashMap<>();
        this.categories = new HashMap<>();
        this.users = new HashMap<>();
        this.availablePlans = new HashMap<>();
        this.inventory = new Inventory();
        this.tas = new TAS();
        this.pos = new POS(tas);
        this.deliveryCalculator = new DeliveryCalculator();
        this.pendingDeliveries = new HashMap<>();
        this.totalRevenue = 0.0;
        this.currentUser = null;
        this.currentSession = null;
    }

    // ============================================================
    // GROUPE 1 — AUTHENTIFICATION
    // ============================================================

    /**
     * Connecte un utilisateur. Retourne son rôle, ou null si échec.
     */
    public String login(String username, String password) {
        User user = users.get(username);
        if (user == null) {
            System.out.println("Erreur : utilisateur '" + username + "' inconnu.");
            return null;
        }
        if (!user.checkPassword(password)) {
            System.out.println("Erreur : mot de passe incorrect.");
            return null;
        }
        this.currentUser = user;
        System.out.println("Connecté en tant que " + user.getRole() + " : " + username);
        return user.getRole();
    }

    public void logout() {
        if (currentUser == null) {
            System.out.println("Aucun utilisateur connecté.");
            return;
        }
        System.out.println("Déconnexion de " + currentUser.getUsername());
        currentUser = null;
        currentSession = null;  // on ferme aussi toute session ouverte
    }

    public User getCurrentUser() {
        return currentUser;
    }

    // ============================================================
    // GROUPE 2 — SETUP + CATALOGUE
    // ============================================================

    /**
     * Charge la configuration par défaut.
     */
    public void setup() {
        // 1. Créer les 3 plans de remise et les enregistrer
        availablePlans.put("normal", new NormalPlan());
        availablePlans.put("prime", new PrimePlan());
        availablePlans.put("platinum", new PlatinumPlan());

        // 2. Créer les 3 catégories obligatoires (R2b)
        categories.put("fruits-and-vegetables", new Category("fruits-and-vegetables"));
        categories.put("dairy", new Category("dairy"));
        categories.put("meat", new Category("meat"));

        // 3. Créer le manager "ceo" (utilisateur imposé par le sujet)
        Manager ceo = new Manager("Default", "CEO", "ceo", "123456789");
        users.put("ceo", ceo);

        // 4. Créer un cashier de test
        Cashier cashier = new Cashier("Test", "Cashier", "cashier1", "pwd");
        users.put("cashier1", cashier);

        // 5. Créer un customer de test avec une carte bancaire
        Customer customer = new Customer("Test", "Customer", "customer1", "1 rue Test", "pwd");
        BankCard card = new BankCard("1111", "0000", 500.0);
        customer.setBankCard(card);
        tas.registerCard(card);
        users.put("customer1", customer);

        // 6. Inscrire le manager comme observateur de l'inventaire (R9)
        ManagerObserver mgrObs = new ManagerObserver("ceo");
        inventory.registerObserver(mgrObs);

        System.out.println("Configuration par défaut chargée.");
        System.out.println("  - Manager : ceo / 123456789");
        System.out.println("  - Cashier : cashier1 / pwd");
        System.out.println("  - Customer : customer1 / pwd (carte 1111, PIN 0000, solde 500€)");
        System.out.println("  - Catégories : fruits-and-vegetables, dairy, meat");
        System.out.println("  - Plans : normal, prime, platinum");
    }

    public void registerCashier(String firstName, String lastName, String username, String password) {
        if (!(currentUser instanceof Manager)) {
            System.out.println("Erreur : seul un manager peut ajouter un caissier.");
            return;
        }
        if (users.containsKey(username)) {
            System.out.println("Erreur : le username '" + username + "' est déjà utilisé.");
            return;
        }
        Cashier c = new Cashier(firstName, lastName, username, password);
        users.put(username, c);
        System.out.println("Caissier " + username + " ajouté.");
    }

    public void registerCustomer(String firstName, String lastName, String username, String address, String password) {
        if (!(currentUser instanceof Manager)) {
            System.out.println("Erreur : seul un manager peut ajouter un client.");
            return;
        }
        if (users.containsKey(username)) {
            System.out.println("Erreur : le username '" + username + "' est déjà utilisé.");
            return;
        }
        Customer c = new Customer(firstName, lastName, username, address, password);
        // Auto-génération d'une carte bancaire de test
        String cardNumber = "C" + System.currentTimeMillis() % 100000;
        BankCard card = new BankCard(cardNumber, "0000", 1000.0);
        c.setBankCard(card);
        tas.registerCard(card);
        users.put(username, c);
        System.out.println("Client " + username + " ajouté (carte " + cardNumber + ", PIN 0000).");
    }

    public void addItem(String itemName, String categoryName, double unitPrice, double weight, int initialStock) {
        if (!(currentUser instanceof Manager)) {
            System.out.println("Erreur : seul un manager peut ajouter un article.");
            return;
        }
        // Créer la catégorie à la volée si elle n'existe pas (R6b)
        Category cat = categories.get(categoryName);
        if (cat == null) {
            cat = new Category(categoryName);
            categories.put(categoryName, cat);
            System.out.println("  (Catégorie '" + categoryName + "' créée automatiquement)");
        }
        Item item = new Item(itemName, cat, unitPrice, weight, initialStock);
        catalog.put(itemName, item);
        System.out.println("Article '" + itemName + "' ajouté au catalogue.");
        
        // R9 : surveillance automatique des articles perissables (meat, dairy).
        // Tout article ajoute dans ces categories recoit un seuil de stock 
        // bas par defaut. L'alerte Observer se declenche automatiquement 
        // lorsque le stock passe sous ce seuil.
        if (categoryName.equals("meat") || categoryName.equals("dairy")) {
            inventory.setThreshold(item, 3);
            System.out.println("  (Surveillance R9 activee : alerte si stock < 3)");
    }
    }

    public void restock(String itemName, int quantity) {
        if (!(currentUser instanceof Manager)) {
            System.out.println("Erreur : seul un manager peut réapprovisionner.");
            return;
        }
        Item item = catalog.get(itemName);
        if (item == null) {
            System.out.println("Erreur : article '" + itemName + "' inconnu.");
            return;
        }
        inventory.increaseStock(item, quantity);
        System.out.println(quantity + " unités ajoutées à '" + itemName + "' (nouveau stock : " + item.getStock() + ").");
    }

    public void setCategoryDiscount(String categoryName, int discountPercent) {
        if (!(currentUser instanceof Manager)) {
            System.out.println("Erreur : seul un manager peut modifier les politiques de prix.");
            return;
        }
        Category cat = categories.get(categoryName);
        if (cat == null) {
            System.out.println("Erreur : catégorie '" + categoryName + "' inconnue.");
            return;
        }
        cat.setPricingPolicy(new PercentagePolicy(discountPercent / 100.0));
        System.out.println("Remise de " + discountPercent + "% appliquée à la catégorie '" + categoryName + "'.");
    }

    // ============================================================
    // GROUPE 3 — PLANS CLIENTS
    // ============================================================

    public void subscribeToPlan(String planName) {
        if (!(currentUser instanceof Customer)) {
            System.out.println("Erreur : seul un client peut souscrire à un plan.");
            return;
        }
        DiscountPlan plan = availablePlans.get(planName);
        if (plan == null) {
            System.out.println("Erreur : plan '" + planName + "' inconnu.");
            return;
        }
        Customer c = (Customer) currentUser;
        // Débiter immédiatement la cotisation annuelle
        double fee = plan.getAnnualFee();
        if (fee > 0) {
            BankCard card = c.getBankCard();
            if (card == null || card.getBalance() < fee) {
                System.out.println("Erreur : solde insuffisant pour souscrire (" + fee + "€ requis).");
                return;
            }
            card.debit(fee);
            totalRevenue += fee;  // la cotisation compte dans le revenu
            System.out.println("Cotisation de " + fee + "€ débitée.");
        }
        c.setPlan(plan);
        System.out.println("Client " + c.getUsername() + " abonné au plan '" + planName + "'.");
    }

    // ============================================================
    // GROUPE 4 — CHECKOUT + LIVRAISON
    // ============================================================

    public void startCheckout(String customerUsername) {
        if (!(currentUser instanceof Cashier)) {
            System.out.println("Erreur : seul un caissier peut ouvrir une caisse.");
            return;
        }
        User u = users.get(customerUsername);
        if (!(u instanceof Customer)) {
            System.out.println("Erreur : client '" + customerUsername + "' inconnu.");
            return;
        }
        Customer customer = (Customer) u;
        currentSession = new CheckoutSession((Cashier) currentUser, customer);

        // Si une demande de livraison est en attente pour ce client, on l'attache
        DeliveryRequest pending = pendingDeliveries.remove(customerUsername);
        if (pending != null) {
            currentSession.attachDeliveryRequest(pending);
            System.out.println("Livraison en attente attachée : " + pending);
        }

        System.out.println("Session de caisse ouverte pour " + customerUsername + " (plan : " + customer.getPlan().getName() + ").");
    }

    public void scanItem(String itemName, int quantity) {
        if (currentSession == null) {
            System.out.println("Erreur : aucune session de caisse ouverte.");
            return;
        }
        Item item = catalog.get(itemName);
        if (item == null) {
            System.out.println("Erreur : article '" + itemName + "' inconnu.");
            return;
        }
        if (item.getStock() < quantity) {
            System.out.println("Erreur : stock insuffisant pour '" + itemName + "' (demandé : " + quantity + ", disponible : " + item.getStock() + ").");
            return;
        }
        currentSession.scanItem(item, quantity);
        System.out.println(quantity + " x " + itemName + " = " + (item.getUnitPrice() * quantity) + "€");
    }

    public void requestDelivery(String address) {
        if (!(currentUser instanceof Customer)) {
            System.out.println("Erreur : seul un client peut demander une livraison.");
            return;
        }
        // Distance simulée à partir de l'adresse (cf. décision dans le rapport)
        double simulatedDistance = 5.0 + Math.abs(address.hashCode() % 30);
        DeliveryRequest req = new DeliveryRequest(address, simulatedDistance);
        pendingDeliveries.put(currentUser.getUsername(), req);
        System.out.println("Demande de livraison enregistrée pour " + currentUser.getUsername() + " : " + req);
    }

    public double computeBill() {
        if (currentSession == null) {
            System.out.println("Erreur : aucune session de caisse ouverte.");
            return 0.0;
        }
        // 1. Total des articles (avec remises catégories + plan client)
        double itemsTotal = currentSession.computeBill();

        // 2. Ajout des frais de livraison si demande attachée
        double deliveryFee = 0.0;
        DeliveryRequest req = currentSession.getDeliveryRequest();
        if (req != null) {
            try {
                double totalWeight = currentSession.getCart().computeTotalWeight();
                double rawTotal = currentSession.getCart().computeRawTotal();
                deliveryFee = deliveryCalculator.calculateFee(
                        totalWeight, req.getDistanceKm(), rawTotal,
                        currentSession.getCustomer().getPlan()
                );
            } catch (IllegalArgumentException e) {
                System.out.println("Avertissement livraison : " + e.getMessage());
                deliveryFee = 0.0;  // pas de livraison facturée si refusée
            }
        }
        double finalBill = itemsTotal + deliveryFee;
        System.out.println("Total articles : " + itemsTotal + "€");
        if (deliveryFee > 0) System.out.println("Frais de livraison : " + deliveryFee + "€");
        System.out.println("TOTAL À PAYER : " + finalBill + "€");
        return finalBill;
    }

    // ============================================================
    // GROUPE 5 — PAIEMENT
    // ============================================================

    public PaymentResult pay(String cardNumber, String pin) {
        if (currentSession == null) {
            System.out.println("Erreur : aucune session à payer.");
            return null;
        }
        // Recalcul du montant à débiter
        double amount = computeBill();

        // Délégation au POS
        PaymentResult result = pos.processPayment(cardNumber, pin, amount);

        if (result == PaymentResult.SUCCESS) {
            // Décrémenter l'inventaire (déclenche éventuellement R9 via l'Observer)
            for (Map.Entry<Item, Integer> entry : currentSession.getCart().getItems().entrySet()) {
                inventory.decreaseStock(entry.getKey(), entry.getValue());
            }
            totalRevenue += amount;
            System.out.println("Paiement de " + amount + "€ accepté. Reçu imprimé.");
            currentSession.close();
            currentSession = null;
        } else {
            System.out.println("Paiement refusé : " + result);
        }
        return result;
    }

    public void simulatePayment(String outcome) {
        try {
            PaymentResult forced = PaymentResult.valueOf(outcome);
            pos.simulateNextPayment(forced);
            System.out.println("Prochain paiement forcé à : " + forced);
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : outcome '" + outcome + "' invalide. Attendu : SUCCESS, INSUFFICIENT_FUNDS, PIN_WRONG, AUTH_DENIED");
        }
    }

    // ============================================================
    // GROUPE 6 — VUES MANAGER
    // ============================================================

    public void showInventory() {
        if (!(currentUser instanceof Manager)) {
            System.out.println("Erreur : seul un manager peut consulter l'inventaire.");
            return;
        }
        System.out.println("=== Inventaire ===");
        for (Item item : catalog.values()) {
            int threshold = inventory.getThreshold(item);
            String marker = (threshold > 0 && item.getStock() < threshold) ? "  ⚠ STOCK BAS" : "";
            System.out.println("  " + item + marker);
        }
    }

    public void showRevenue() {
        if (!(currentUser instanceof Manager)) {
            System.out.println("Erreur : seul un manager peut consulter le revenu.");
            return;
        }
        System.out.println("Revenu total : " + totalRevenue + "€");
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    // ============================================================
    // UTILITAIRE — exposer les composants internes (utile pour le CLI/Inventory)
    // ============================================================

    public Inventory getInventory() {
        return inventory;
    }

    // ============================================================
    // RUNTEST — exécute un fichier de scénario CLI
    // ============================================================

    /**
     * NOTE : la vraie boucle d'exécution des commandes est dans la classe CLI
     * (codée par ton collègue). Cette méthode est un utilitaire que le CLI
     * pourra appeler pour lire un fichier ligne par ligne.
     */
    public void runTest(String filePath) {
        System.out.println("[NB : runTest doit être implémenté côté CLI]");
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                System.out.println("> " + line);
                // Le parsing et le dispatch sont la responsabilité du CLI
            }
        } catch (IOException e) {
            System.out.println("Erreur lecture fichier : " + e.getMessage());
        }
    }
}