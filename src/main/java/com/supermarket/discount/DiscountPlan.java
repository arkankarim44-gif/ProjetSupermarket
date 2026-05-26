package com.supermarket.discount;

/**
 * Interface (contrat) pour les plans de remise client.
 * 
 * Implémente le pattern STRATEGY :
 * - Chaque plan est une stratégie différente pour calculer une remise.
 * - Les plans sont interchangeables via cette interface commune.
 * - Ajouter un nouveau plan = créer une nouvelle classe qui implémente
 *   cette interface, SANS modifier le code existant (principe Open/Closed).
 * 
 * Couvre les exigences R5 et R5b du sujet.
 */
public interface DiscountPlan {

    /**
     * Calcule le montant final après application de la remise.
     * 
     * @param rawTotal le total brut du panier (avant remise client)
     * @return le total après remise (≤ rawTotal)
     */
    double applyDiscount(double rawTotal);

    /**
     * Renvoie le nom du plan (utile pour l'affichage et les logs).
     */
    String getName();

    /**
     * Renvoie le coût annuel d'adhésion à ce plan (en euros).
     * Sera débité immédiatement lors de la souscription (commande subscribeToPlan).
     */
    double getAnnualFee();

    /**
     * Renvoie le pourcentage de remise appliqué sur la livraison (R8b).
     * Exemple : 0.5 pour prime (50% de réduction sur la livraison)
     *          1.0 pour platinum (livraison gratuite)
     *          0.0 pour normal (pas de réduction)
     */
    double getDeliveryDiscountRate();
}