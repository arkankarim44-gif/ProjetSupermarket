package com.supermarket;

import com.supermarket.core.Supermarket;

public class App {
    public static void main(String[] args) {
        Supermarket market = new Supermarket();

        System.out.println("=== ÉTAPE 1 : Setup ===");
        market.setup();

        System.out.println("\n=== ÉTAPE 2 : Le manager configure le catalogue ===");
        market.login("ceo", "123456789");
        market.addItem("milk", "dairy", 2.50, 1.0, 10);
        market.addItem("apple", "fruits-and-vegetables", 0.80, 0.2, 50);
        market.addItem("steak", "meat", 8.00, 0.3, 5);
        market.setCategoryDiscount("fruits-and-vegetables", 10);
        market.logout();

        System.out.println("\n=== ÉTAPE 3 : Le client se connecte et passe prime ===");
        market.login("customer1", "pwd");
        market.subscribeToPlan("prime");
        market.requestDelivery("12 rue de Paris");
        market.logout();

        System.out.println("\n=== ÉTAPE 4 : Le caissier ouvre la caisse ===");
        market.login("cashier1", "pwd");
        market.startCheckout("customer1");
        market.scanItem("milk", 5);
        market.scanItem("apple", 20);
        market.scanItem("steak", 3);
        market.computeBill();

        System.out.println("\n=== ÉTAPE 5 : Paiement ===");
        market.pay("1111", "0000");
        market.logout();

        System.out.println("\n=== ÉTAPE 6 : Le manager vérifie inventaire et revenu ===");
        market.login("ceo", "123456789");
        market.showInventory();
        market.showRevenue();
    }
}