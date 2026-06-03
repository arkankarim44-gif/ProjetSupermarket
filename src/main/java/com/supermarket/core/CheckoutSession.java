package com.supermarket.core;

import com.supermarket.model.Cart;
import com.supermarket.model.Cashier;
import com.supermarket.model.Customer;
import com.supermarket.model.Item;
import com.supermarket.delivery.DeliveryRequest;
import com.supermarket.pricing.PricingPolicy;

import java.util.Map;

/**
 * Représente une session de caisse en cours.
 * 
 * Une session est ouverte par un cashier via la commande CLI startCheckout
 * et reste active jusqu'au paiement réussi (commande pay).
 * 
 * Elle mémorise l'état de la transaction en cours :
 * - le caissier qui opère
 * - le client servi
 * - le panier d'articles scannés
 * - éventuellement une demande de livraison
 * 
 * Choix de design (voir rapport, Décision 10) :
 * - La session porte sa propre logique de calcul de la facture (computeBill).
 *   La logique reste près des données qu'elle manipule (cohésion forte).
 * - L'état "fermée" est représenté par un booléen interne (isClosed) plutôt
 *   que par destruction de l'objet. Plus traçable pour le débogage et les logs.
 */
public class CheckoutSession {

    private Cashier cashier;
    private Customer customer;
    private Cart cart;
    private DeliveryRequest deliveryRequest;   // null si pas de livraison demandée
    private boolean closed;

    /**
     * Ouvre une nouvelle session pour un cashier et un customer donnés.
     */
    public CheckoutSession(Cashier cashier, Customer customer) {
        this.cashier = cashier;
        this.customer = customer;
        this.cart = new Cart();
        this.deliveryRequest = null;
        this.closed = false;
    }

    // ============================================================
    // GETTERS
    // ============================================================

    public Cashier getCashier() {
        return cashier;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Cart getCart() {
        return cart;
    }

    public DeliveryRequest getDeliveryRequest() {
        return deliveryRequest;
    }

    public boolean isClosed() {
        return closed;
    }

    // ============================================================
    // OPÉRATIONS DE LA SESSION
    // ============================================================

    /**
     * Scanne un article dans le panier.
     * 
     * @throws IllegalStateException si la session est déjà fermée
     */
    public void scanItem(Item item, int quantity) {
        if (closed) {
            throw new IllegalStateException("Impossible de scanner : session déjà fermée.");
        }
        cart.addItem(item, quantity);
    }

    /**
     * Attache une demande de livraison à la session.
     * 
     * @throws IllegalStateException si la session est déjà fermée
     */
    public void attachDeliveryRequest(DeliveryRequest request) {
        if (closed) {
            throw new IllegalStateException("Impossible d'attacher une livraison : session déjà fermée.");
        }
        this.deliveryRequest = request;
    }

    /**
     * Calcule la facture totale de cette session.
     * 
     * Étapes successives :
     * 1. Total brut du panier (somme prix unitaires × quantités)
     * 2. Application des politiques de prix par catégorie (R6)
     *    -> on parcourt chaque article et on remplace son prix par
     *       le prix après politique de catégorie, le cas échéant.
     * 3. Application de la remise du plan client (R5)
     *    -> ex: -20% si prime et total >= 50€
     * 
     * NOTE : la livraison N'EST PAS encore incluse ici.
     *        Elle sera ajoutée par Supermarket.computeBill() qui
     *        appelle d'abord cette méthode puis ajoute les frais
     *        de livraison via DeliveryCalculator si nécessaire.
     * 
     * @return le total à payer (hors livraison)
     */
    public double computeBill() {
        double total = 0.0;

        // 1 & 2 — pour chaque article : applique la politique de prix de sa catégorie
        for (Map.Entry<Item, Integer> entry : cart.getItems().entrySet()) {
            Item item = entry.getKey();
            int quantity = entry.getValue();

            double unitPrice = item.getUnitPrice();

            // Politique de prix par catégorie (R6) — si la catégorie en a une
            PricingPolicy categoryPolicy = item.getCategory().getPricingPolicy();
            if (categoryPolicy != null) {
                unitPrice = categoryPolicy.applyPolicy(unitPrice);
            }

            total += unitPrice * quantity;
        }

        // 3 — Application de la remise du plan client (R5)
        // Le plan sait s'appliquer lui-même (Strategy pattern)
        total = customer.getPlan().applyDiscount(total);

        return total;
    }

    /**
     * Ferme la session (appelée après un paiement réussi).
     * Une fois fermée, la session ne peut plus accepter de nouvelles opérations.
     */
    public void close() {
        this.closed = true;
    }
}