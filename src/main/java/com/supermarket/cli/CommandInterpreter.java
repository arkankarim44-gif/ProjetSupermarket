package com.supermarket.cli;

import com.supermarket.core.Supermarket;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

/**
 * Interpréteur de commandes pour le système de caisse.
 * Parse les chaînes de caractères et délègue l'exécution à la façade Supermarket.
 */
public class CommandInterpreter {

    private final Supermarket core;

    public CommandInterpreter() {
        // Initialisation de la façade (le cœur du système)
        this.core = new Supermarket();
        
        // Optionnel : On peut forcer le chargement de la configuration par défaut au lancement
        // core.setup(); 
    }

    /**
     * Reçoit une ligne de commande, la découpe et appelle la méthode appropriée.
     */
    public void execute(String line) {
        // Ignorer les lignes vides ou les commentaires (utile pour les fichiers de test)
        if (line == null || line.trim().isEmpty() || line.trim().startsWith("#")) {
            return;
        }

        // Découpage de la commande par les espaces
        String[] tokens = line.trim().split("\\s+");
        String command = tokens[0];
        String[] args;

        // Gestion du symbole "<>" qui signifie "sans arguments"
        if (tokens.length >= 2 && tokens[1].equals("<>")) {
            args = new String[0];
        } else {
            // S'il y a des arguments, on les récupère (tout sauf le premier token)
            args = Arrays.copyOfRange(tokens, 1, tokens.length);
        }

        try {
            // Dispatching vers la bonne méthode du Core
            switch (command) {
                // --- AUTHENTIFICATION ---
                case "login":
                    if (checkArgs(command, args, 2)) core.login(args[0], args[1]);
                    break;
                case "logout":
                    if (checkArgs(command, args, 0)) core.logout();
                    break;

                // --- CONFIGURATION ET CATALOGUE ---
                case "setup":
                    if (checkArgs(command, args, 0)) core.setup();
                    break;
                case "registerCashier":
                    if (checkArgs(command, args, 4)) core.registerCashier(args[0], args[1], args[2], args[3]);
                    break;
                case "registerCustomer":
                    if (checkArgs(command, args, 5)) core.registerCustomer(args[0], args[1], args[2], args[3], args[4]);
                    break;
                case "addItem":
                    if (checkArgs(command, args, 5)) {
                        core.addItem(args[0], args[1], Double.parseDouble(args[2]), Double.parseDouble(args[3]), Integer.parseInt(args[4]));
                    }
                    break;
                case "restock":
                    if (checkArgs(command, args, 2)) core.restock(args[0], Integer.parseInt(args[1]));
                    break;
                case "setCategoryDiscount":
                    if (checkArgs(command, args, 2)) core.setCategoryDiscount(args[0], Integer.parseInt(args[1]));
                    break;

                // --- PLANS ET ABONNEMENTS ---
                case "subscribeToPlan":
                    if (checkArgs(command, args, 1)) core.subscribeToPlan(args[0]);
                    break;

                // --- CAISSE ET ACHATS ---
                case "startCheckout":
                    if (checkArgs(command, args, 1)) core.startCheckout(args[0]);
                    break;
                case "scanItem":
                    if (checkArgs(command, args, 2)) core.scanItem(args[0], Integer.parseInt(args[1]));
                    break;
                case "computeBill":
                    if (checkArgs(command, args, 0)) core.computeBill();
                    break;
                case "requestDelivery":
                    if (checkArgs(command, args, 1)) core.requestDelivery(args[0]);
                    break;
                case "pay":
                    if (checkArgs(command, args, 2)) core.pay(args[0], args[1]);
                    break;
                case "simulatePayment":
                    if (checkArgs(command, args, 1)) core.simulatePayment(args[0]);
                    break;

                // --- VUES MANAGER ET SYSTEME ---
                case "showInventory":
                    if (checkArgs(command, args, 0)) core.showInventory();
                    break;
                case "showRevenue":
                    if (checkArgs(command, args, 0)) core.showRevenue();
                    break;
                case "runTest":
                    if (checkArgs(command, args, 1)) runTestFile(args[0]);
                    break;
                case "help":
                    if (checkArgs(command, args, 0)) printHelp();
                    break;

                default:
                    System.out.println("Erreur : commande inconnue '" + command + "'. Tapez 'help <>' pour la liste des commandes.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Erreur de syntaxe : un nombre était attendu pour l'un des arguments de la commande '" + command + "'.");
        } catch (Exception e) {
            System.out.println("Erreur inattendue lors de l'exécution de '" + command + "' : " + e.getMessage());
        }
    }

    /**
     * Vérifie si le nombre d'arguments fournis correspond au nombre attendu
     */
    private boolean checkArgs(String command, String[] args, int expectedCount) {
        if (args.length != expectedCount) {
            System.out.println("Erreur de syntaxe pour '" + command + "' : " + expectedCount + " arguments attendus, " + args.length + " fournis.");
            return false;
        }
        return true;
    }

    /**
     * Exécute un fichier de scénario (implémentation de la commande runTest).
     */
    private void runTestFile(String filePath) {
        System.out.println("--- Exécution du scénario : " + filePath + " ---");
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // On affiche la ligne lue pour le suivi, sauf si c'est une ligne vide
                if (!line.trim().isEmpty()) {
                    System.out.println("\n[runTest] > " + line.trim());
                    // Appel récursif de execute pour traiter la ligne lue dans le fichier
                    execute(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Erreur lors de la lecture du fichier : " + e.getMessage());
        }
        System.out.println("--- Fin du scénario ---");
    }

    /**
     * Affiche l'aide utilisateur (implémentation de la commande help).
     */
    private void printHelp() {
        System.out.println("====== LISTE DES COMMANDES DISPONIBLES ======");
        System.out.println("  login <username> <password>");
        System.out.println("  logout <>");
        System.out.println("  setup <>");
        System.out.println("  registerCashier <firstName> <lastName> <username> <password>");
        System.out.println("  registerCustomer <firstName> <lastName> <username> <address> <password>");
        System.out.println("  addItem <itemName> <categoryName> <unitPrice> <weight> <initialStock>");
        System.out.println("  restock <itemName> <quantity>");
        System.out.println("  setCategoryDiscount <categoryName> <discountPercent>");
        System.out.println("  subscribeToPlan <planName>");
        System.out.println("  startCheckout <customerUsername>");
        System.out.println("  scanItem <itemName> <quantity>");
        System.out.println("  computeBill <>");
        System.out.println("  requestDelivery <address>");
        System.out.println("  pay <cardNumber> <pin>");
        System.out.println("  simulatePayment <outcome>");
        System.out.println("  showInventory <>");
        System.out.println("  showRevenue <>");
        System.out.println("  runTest <testScenario-file>");
        System.out.println("  help <>");
        System.out.println("  exit           (Quitte l'application)");
        System.out.println("=============================================");
    }
}
