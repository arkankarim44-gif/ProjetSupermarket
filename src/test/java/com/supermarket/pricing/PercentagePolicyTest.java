package com.supermarket.pricing;

import org.junit.Test;
import static org.junit.Assert.*;

public class PercentagePolicyTest {

    @Test
    public void testApplyPolicyReducesPriceCorrectly() {
        PricingPolicy p = new PercentagePolicy(0.10);  // -10%
        assertEquals(90.0, p.applyPolicy(100.0), 0.001);
        assertEquals(9.0, p.applyPolicy(10.0), 0.001);
    }

    @Test
    public void testApplyPolicyWithZeroRate() {
        PricingPolicy p = new PercentagePolicy(0.0);  // 0% (pas de remise)
        assertEquals(100.0, p.applyPolicy(100.0), 0.001);
    }

    @Test
    public void testApplyPolicyWithFullDiscount() {
        PricingPolicy p = new PercentagePolicy(1.0);  // -100% (gratuit)
        assertEquals(0.0, p.applyPolicy(100.0), 0.001);
    }

    @Test
    public void testGetNameFormatsCorrectly() {
        assertEquals("-10%", new PercentagePolicy(0.10).getName());
        assertEquals("-5%", new PercentagePolicy(0.05).getName());
        assertEquals("-25%", new PercentagePolicy(0.25).getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeRateThrows() {
        new PercentagePolicy(-0.1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRateAboveOneThrows() {
        new PercentagePolicy(1.5);
    }
}