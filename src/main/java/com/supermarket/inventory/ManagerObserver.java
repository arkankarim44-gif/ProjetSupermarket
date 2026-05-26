package com.supermarket.inventory;

import com.supermarket.model.Item;

/**
 * Observateur "Manager" : affiche une alerte en console quand
 * un article passe sous son seuil de stock bas.
 * 
 * En contexte réel, cette classe pourrait envoyer un email, 
 * pousser une notification, écrire dans un fichier de log, etc.
 * Ici on garde une implémentation simple en console pour les tests.
 */
public class ManagerObserver implements StockObserver {

    private String managerName;

    public ManagerObserver(String managerName) {
        this.managerName = managerName;
    }

    @Override
    public void onLowStock(Item item, int currentStock) {
        System.out.println(
            "[ALERTE STOCK -> " + managerName + "] "
            + "Article '" + item.getName() + "' "
            + "(catégorie : " + item.getCategory().getName() + ") "
            + "à " + currentStock + " unités. "
            + "Pensez à réapprovisionner."
        );
    }
}