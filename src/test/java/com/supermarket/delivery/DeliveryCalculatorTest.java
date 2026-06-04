package com.supermarket.delivery;

import com.supermarket.discount.NormalPlan;
import com.supermarket.discount.PlatinumPlan;
import com.supermarket.discount.PrimePlan;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeliveryCalculatorTest {

    private DeliveryCalculator calc;

    @Before
    public void setUp() {
        calc = new DeliveryCalculator();
    }

    @Test
    public void testLightShortDistanceFixedFee() {
        // 5kg, 20km, total 30€, plan normal → tarif fixe 15€
        double fee = calc.calculateFee(5.0, 20.0, 30.0, new NormalPlan());
        assertEquals(15.0, fee, 0.001);
    }

    @Test
    public void testHeavyLoadFixedFeePlusPercentage() {
        // 20kg, 40km, total 100€, plan normal → 15€ + 5% de 100€ = 20€
        double fee = calc.calculateFee(20.0, 40.0, 100.0, new NormalPlan());
        assertEquals(20.0, fee, 0.001);
    }

    @Test
    public void testLongDistanceLightLoadTreatedAsHeavyRule() {
        // 5kg mais 50km > 30km → règle "lourde" appliquée : 15 + 5% × 30 = 16.50
        double fee = calc.calculateFee(5.0, 50.0, 30.0, new NormalPlan());
        assertEquals(16.50, fee, 0.001);
    }

    @Test
    public void testPrimePlanHalvesFee() {
        // Tarif fixe 15€ × 0.5 (prime) = 7.50€
        double fee = calc.calculateFee(5.0, 20.0, 30.0, new PrimePlan());
        assertEquals(7.50, fee, 0.001);
    }

    @Test
    public void testPlatinumPlanGivesFreeDelivery() {
        double fee = calc.calculateFee(5.0, 20.0, 30.0, new PlatinumPlan());
        assertEquals(0.0, fee, 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWeightAboveLimitThrows() {
        // Poids > 50kg → refus
        calc.calculateFee(60.0, 10.0, 50.0, new NormalPlan());
    }
}