package com.supermarket.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Panier d'un client en cours de checkout.
 * Stocke les articles scannés avec leur quantité.
 * 
 * On utilise une HashMap<Item, Integer>
 *   = l'équivalent d'un dict en Python : {item: quantity}
 */
public class Cart {

    // Map = équivalent dict Python
    // HashMap = une implémentation concrète de Map
    private Map<Item, Integer> items;

    public Cart() {
        this.items = new HashMap<>();
        // ^ le <> à droite est vide : Java déduit le type depuis la déclaration
    }

    /**
     * Ajoute un article au panier, ou augmente sa quantité s'il y est déjà.
     */
    public void addItem(Item item, int quantity) {
        // getOrDefault(key, defaultValue) : équivalent Python dict.get(key, default)
        int currentQuantity = items.getOrDefault(item, 0);
        items.put(item, currentQuantity + quantity);
    }

    /**
     * Calcule le total brut (sans aucune remise) du panier.
     */
    public double computeRawTotal() {
        double total = 0.0;
        // Boucle "for-each" : équivalent Python : for item, qty in items.items():
        for (Map.Entry<Item, Integer> entry : items.entrySet()) {
            Item item = entry.getKey();
            int quantity = entry.getValue();
            total += item.getUnitPrice() * quantity;
        }
        return total;
    }

    /**
     * Calcule le poids total du panier (utile pour la livraison).
     */
    public double computeTotalWeight() {
        double weight = 0.0;
        for (Map.Entry<Item, Integer> entry : items.entrySet()) {
            weight += entry.getKey().getWeight() * entry.getValue();
        }
        return weight;
    }

    /**
     * Vérifie si le panier est vide.
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Renvoie la map des items (en lecture seule de fait).
     * Utile pour appliquer les politiques de prix catégorie par catégorie.
     */
    public Map<Item, Integer> getItems() {
        return items;
    }
}