package com.supermarket.discount;

import org.junit.Test;
import static org.junit.Assert.*;

public class DiscountPlanTest {

    @Test
    public void testNormalPlanAppliesNoDiscount() {
        DiscountPlan plan = new NormalPlan();
        assertEquals(100.0, plan.applyDiscount(100.0), 0.001);
        assertEquals(0.0, plan.getAnnualFee(), 0.001);
        assertEquals(0.0, plan.getDeliveryDiscountRate(), 0.001);
        assertEquals("normal", plan.getName());
    }

    @Test
    public void testPrimePlanBelowThresholdNoDiscount() {
        DiscountPlan plan = new PrimePlan();
        // Sous 50€ : pas de remise
        assertEquals(49.99, plan.applyDiscount(49.99), 0.001);
    }

    @Test
    public void testPrimePlanAtThresholdAppliesDiscount() {
        DiscountPlan plan = new PrimePlan();
        // À 50€ exactement : remise 20%
        assertEquals(40.0, plan.applyDiscount(50.0), 0.001);
    }

    @Test
    public void testPrimePlanAboveThresholdAppliesDiscount() {
        DiscountPlan plan = new PrimePlan();
        assertEquals(80.0, plan.applyDiscount(100.0), 0.001);  // -20%
        assertEquals(50.0, plan.getAnnualFee(), 0.001);
        assertEquals(0.5, plan.getDeliveryDiscountRate(), 0.001);
        assertEquals("prime", plan.getName());
    }

    @Test
    public void testPlatinumPlanAlwaysAppliesDiscount() {
        DiscountPlan plan = new PlatinumPlan();
        assertEquals(7.0, plan.applyDiscount(10.0), 0.001);     // -30% même sur petit montant
        assertEquals(70.0, plan.applyDiscount(100.0), 0.001);
        assertEquals(200.0, plan.getAnnualFee(), 0.001);
        assertEquals(1.0, plan.getDeliveryDiscountRate(), 0.001);  // livraison gratuite
        assertEquals("platinum", plan.getName());
    }
}