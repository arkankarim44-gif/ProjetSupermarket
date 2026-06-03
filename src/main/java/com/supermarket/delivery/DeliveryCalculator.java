package com.supermarket.delivery;

import com.supermarket.discount.DiscountPlan;

/**
 * Calcule les frais de livraison à domicile (R8, R8b).
 * 
 * Règles appliquées (R8) :
 * - Poids < 10 kg ET distance <= 30 km : tarif fixe (15 €)
 * - Poids entre 10 et 50 kg : tarif fixe + pourcentage du total des achats
 * - Poids > 50 kg : livraison REFUSÉE (IllegalArgumentException)
 * 
 * Le tarif final tient compte du plan de fidélité du client (R8b) :
 * - Le DiscountPlan fournit son propre taux de remise livraison
 *   via getDeliveryDiscountRate() (par exemple 0.5 pour prime, 1.0 pour platinum)
 * - Cette information est portée par chaque plan, pas par le calculateur,
 *   ce qui respecte le pattern Strategy et le principe Open/Closed (R5b).
 */
public class DeliveryCalculator {

    // ============================================================
    // CONSTANTES DE CONFIGURATION
    // ============================================================
    // Les valeurs ci-dessous reprennent les exemples du sujet R8.

    private static final double LIGHT_WEIGHT_THRESHOLD = 10.0;     // kg
    private static final double MAX_ALLOWED_WEIGHT     = 50.0;     // kg, au-delà la livraison est refusée
    private static final double SHORT_DISTANCE_LIMIT   = 30.0;     // km
    private static final double FIXED_FEE              = 15.0;     // tarif fixe en euros
    private static final double HEAVY_LOAD_PERCENT     = 0.05;     // 5% du total des achats pour les colis 10-50 kg

    /**
     * Calcule les frais de livraison.
     * 
     * @param totalWeight   poids total du panier (en kg)
     * @param distanceKm    distance jusqu'à l'adresse de livraison (en km)
     * @param rawTotal      total brut du panier (utile pour le tarif des colis 10-50 kg)
     * @param customerPlan  plan du client (pour appliquer la remise livraison R8b)
     * @return les frais de livraison en euros (toujours >= 0)
     * @throws IllegalArgumentException si le poids dépasse 50 kg
     */
    public double calculateFee(double totalWeight, double distanceKm, double rawTotal, DiscountPlan customerPlan) {

        // Cas 1 : poids trop élevé → livraison refusée
        if (totalWeight > MAX_ALLOWED_WEIGHT) {
            throw new IllegalArgumentException(
                "Livraison refusée : le poids (" + totalWeight + " kg) dépasse la limite de "
                + MAX_ALLOWED_WEIGHT + " kg autorisée."
            );
        }

        // Calcul du tarif de base selon le poids et la distance
        double baseFee;

        if (totalWeight < LIGHT_WEIGHT_THRESHOLD && distanceKm <= SHORT_DISTANCE_LIMIT) {
            // Cas 2 : colis léger sur courte distance → tarif fixe
            baseFee = FIXED_FEE;
        } else {
            // Cas 3 : colis lourd (10 à 50 kg) OU longue distance
            //         → tarif fixe + pourcentage du total des achats
            baseFee = FIXED_FEE + (rawTotal * HEAVY_LOAD_PERCENT);
        }

        // Application de la remise livraison liée au plan de fidélité (R8b)
        // Le plan sait combien il offre : 0.0 (normal), 0.5 (prime), 1.0 (platinum)
        double deliveryDiscount = customerPlan.getDeliveryDiscountRate();
        double finalFee = baseFee * (1.0 - deliveryDiscount);

        return finalFee;
    }
}