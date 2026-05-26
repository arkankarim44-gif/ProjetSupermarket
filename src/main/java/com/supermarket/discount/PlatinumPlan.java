package com.supermarket.discount;

/**
 * Plan platinum : 200€ d'adhésion annuelle.
 * Remise de 30% sur les achats, peu importe le total.
 * Livraison gratuite.
 */
public class PlatinumPlan implements DiscountPlan {

    private static final double DISCOUNT_RATE = 0.30;   // 30%
    private static final double ANNUAL_FEE = 200.0;

    @Override
    public double applyDiscount(double rawTotal) {
        return rawTotal * (1.0 - DISCOUNT_RATE);   // toujours 30% de remise
    }

    @Override
    public String getName() {
        return "platinum";
    }

    @Override
    public double getAnnualFee() {
        return ANNUAL_FEE;
    }

    @Override
    public double getDeliveryDiscountRate() {
        return 1.0;   // 100% = livraison gratuite
    }
}