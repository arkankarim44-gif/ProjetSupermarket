package com.supermarket.inventory;

import com.supermarket.model.Item;

/**
 * Interface du pattern OBSERVER pour les alertes de stock.
 * 
 * Toute classe qui veut être prévenue quand un article passe
 * sous son seuil de stock bas doit implémenter cette interface
 * et s'enregistrer auprès de l'Inventory.
 */
public interface StockObserver {

    /**
     * Méthode appelée par l'Inventory quand un article passe
     * sous son seuil de stock bas.
     * 
     * @param item l'article concerné
     * @param currentStock le stock actuel (après la décrémentation qui a déclenché l'alerte)
     */
    void onLowStock(Item item, int currentStock);
}