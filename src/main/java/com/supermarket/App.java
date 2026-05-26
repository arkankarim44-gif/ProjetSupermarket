package com.supermarket;

import com.supermarket.model.*;
import com.supermarket.discount.*;
import com.supermarket.payment.*;
import com.supermarket.inventory.*;

public class App {
    public static void main(String[] args) {
        System.out.println("=== Test du système ===\n");

        // Création du TAS et d'une carte de test
        TAS tas = new TAS();
        BankCard testCard = new BankCard("1234567890", "1234", 100.0);
        tas.registerCard(testCard);

        // Création du POS connecté au TAS
        POS pos = new POS(tas);

        // Création de l'inventaire avec un observateur manager
        Inventory inventory = new Inventory();
        ManagerObserver mgr = new ManagerObserver("Alice");
        inventory.registerObserver(mgr);

        // Création d'un article surveillé
        Category dairy = new Category("dairy");
        Item milk = new Item("milk", dairy, 2.50, 1.0, 5);  // 5 en stock
        inventory.setThreshold(milk, 3);  // alerte si stock < 3

        // Simulation : on vend 3 laits → stock passe à 2 → alerte !
        System.out.println("Vente de 3 unités de lait...");
        inventory.decreaseStock(milk, 3);

        // Simulation paiement réussi
        System.out.println("\nPaiement de 7.50€ avec la carte de test...");
        PaymentResult result = pos.processPayment("1234567890", "1234", 7.50);
        System.out.println("Résultat : " + result);
        System.out.println("Solde restant : " + testCard.getBalance() + "€");

        // Simulation paiement avec mauvais PIN
        System.out.println("\nTentative avec mauvais PIN...");
        result = pos.processPayment("1234567890", "9999", 5.0);
        System.out.println("Résultat : " + result);

        // Simulation paiement avec carte inconnue
        System.out.println("\nTentative avec carte inconnue...");
        result = pos.processPayment("0000000000", "1234", 5.0);
        System.out.println("Résultat : " + result);
    }
}