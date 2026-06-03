package com.supermarket.pricing;

/**
 * Politique de prix appliquant un pourcentage de remise constant
 * sur tous les articles d'une catégorie.
 * 
 * Exemple d'utilisation :
 *   PricingPolicy p = new PercentagePolicy(0.10);   // -10%
 *   double prixReduit = p.applyPolicy(100.0);       // = 90.0
 * 
 * Choix de design : une seule classe paramétrable plutôt que
 * plusieurs classes (FruitsPolicy, DairyPolicy, etc.).
 * Plus flexible et conforme au pattern Strategy : pour ajouter
 * un nouveau TYPE de politique (ex: MaxDiscountPolicy avec plafond),
 * on crée une nouvelle classe sans modifier l'existant.
 */
public class PercentagePolicy implements PricingPolicy {

    // Taux de remise entre 0.0 (rien) et 1.0 (100%)
    private double discountRate;

    /**
     * @param discountRate taux de remise (ex: 0.10 pour 10%)
     * @throws IllegalArgumentException si le taux n'est pas entre 0 et 1
     */
    public PercentagePolicy(double discountRate) {
        if (discountRate < 0.0 || discountRate > 1.0) {
            throw new IllegalArgumentException(
                "Le taux de remise doit être entre 0.0 et 1.0, reçu : " + discountRate
            );
        }
        this.discountRate = discountRate;
    }

    @Override
    public double applyPolicy(double originalPrice) {
        return originalPrice * (1.0 - discountRate);
    }

    @Override
    public String getName() {
        // affichage en pourcentage pour la lisibilité (ex: "-10%")
        return "-" + (int)(discountRate * 100) + "%";
    }

    public double getDiscountRate() {
        return discountRate;
    }
}
