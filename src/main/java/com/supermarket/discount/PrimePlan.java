package com.supermarket.discount;

/**
 * Plan prime : 50€ d'adhésion annuelle.
 * Remise de 20% sur les achats SI le total brut est ≥ 50€.
 * Remise de 50% sur les frais de livraison.
 */
public class PrimePlan implements DiscountPlan {

    private static final double THRESHOLD = 50.0;       // seuil pour déclencher la remise
    private static final double DISCOUNT_RATE = 0.20;   // 20%
    private static final double ANNUAL_FEE = 50.0;

    @Override
    public double applyDiscount(double rawTotal) {
        if (rawTotal >= THRESHOLD) {
            return rawTotal * (1.0 - DISCOUNT_RATE);   // 20% de remise
        }
        return rawTotal;   // en dessous du seuil : pas de remise
    }

    @Override
    public String getName() {
        return "prime";
    }

    @Override
    public double getAnnualFee() {
        return ANNUAL_FEE;
    }

    @Override
    public double getDeliveryDiscountRate() {
        return 0.5;   // 50% de réduction sur la livraison
    }
}