package com.supermarket.discount;

/**
 * Plan par défaut : pas de frais, pas de remise.
 */
public class NormalPlan implements DiscountPlan {

    @Override
    public double applyDiscount(double rawTotal) {
        return rawTotal;   // aucune remise : on retourne le total tel quel
    }

    @Override
    public String getName() {
        return "normal";
    }

    @Override
    public double getAnnualFee() {
        return 0.0;
    }

    @Override
    public double getDeliveryDiscountRate() {
        return 0.0;   // pas de remise sur la livraison
    }
}