package com.supermarket.inventory;

import com.supermarket.model.Item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gère le stock de tous les articles du supermarché.
 * 
 * Joue le rôle de "Subject" dans le pattern OBSERVER :
 * - Tient une liste d'observateurs (StockObserver)
 * - Notifie tous les observateurs quand un article passe
 *   sous son seuil individuel de stock bas (R9)
 * 
 * Choix de design : chaque article a son propre seuil 
 * (granularité par article, option B des décisions de conception).
 */
public class Inventory {

    // Liste des observateurs abonnés aux alertes
    private List<StockObserver> observers;

    // Seuil de stock bas, par article
    // (un article sans entrée ici n'est pas surveillé)
    private Map<Item, Integer> thresholds;

    public Inventory() {
        this.observers = new ArrayList<>();
        this.thresholds = new HashMap<>();
    }

    // ============================================================
    // GESTION DES OBSERVATEURS (méthodes du pattern Observer)
    // ============================================================

    /**
     * Abonne un observateur aux alertes de stock.
     */
    public void registerObserver(StockObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Désabonne un observateur.
     */
    public void removeObserver(StockObserver observer) {
        observers.remove(observer);
    }

    /**
     * Notifie tous les observateurs qu'un article est passé sous son seuil.
     * Méthode privée : déclenchée automatiquement depuis decreaseStock.
     */
    private void notifyObservers(Item item, int currentStock) {
        for (StockObserver observer : observers) {
            observer.onLowStock(item, currentStock);
        }
    }

    // ============================================================
    // CONFIGURATION DES SEUILS
    // ============================================================

    /**
     * Définit le seuil de stock bas pour un article.
     * Tant qu'un article n'a pas de seuil défini, il n'est pas surveillé.
     */
    public void setThreshold(Item item, int threshold) {
        thresholds.put(item, threshold);
    }

    /**
     * Renvoie le seuil d'un article, ou -1 s'il n'est pas surveillé.
     */
    public int getThreshold(Item item) {
        return thresholds.getOrDefault(item, -1);
    }

    // ============================================================
    // OPÉRATIONS DE STOCK (avec déclenchement des alertes)
    // ============================================================

    /**
     * Décrémente le stock d'un article (suite à une vente).
     * Si après décrémentation le stock passe sous le seuil défini
     * pour cet article, déclenche une notification aux observateurs.
     */
    public void decreaseStock(Item item, int quantity) {
        // 1. On décrémente effectivement le stock de l'article
        item.decreaseStock(quantity);

        // 2. On vérifie le seuil de cet article (s'il est surveillé)
        Integer threshold = thresholds.get(item);
        if (threshold != null && item.getStock() < threshold) {
            // 3. Sous le seuil : on notifie tous les observateurs abonnés
            notifyObservers(item, item.getStock());
        }
    }

    /**
     * Augmente le stock d'un article (réapprovisionnement).
     */
    public void increaseStock(Item item, int quantity) {
        item.increaseStock(quantity);
    }
}