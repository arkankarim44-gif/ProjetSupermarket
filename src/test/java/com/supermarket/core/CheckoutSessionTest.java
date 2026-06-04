package com.supermarket.core;

import com.supermarket.discount.NormalPlan;
import com.supermarket.discount.PrimePlan;
import com.supermarket.model.*;
import com.supermarket.pricing.PercentagePolicy;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class CheckoutSessionTest {

    private Cashier cashier;
    private Customer customer;
    private Category dairy;
    private Category fruits;
    private Item milk;
    private Item apple;

    @Before
    public void setUp() {
        cashier = new Cashier("Test", "Cashier", "cashier1", "pwd");
        customer = new Customer("Test", "Customer", "customer1", "addr", "pwd");
        dairy = new Category("dairy");
        fruits = new Category("fruits");
        milk = new Item("milk", dairy, 2.50, 1.0, 100);
        apple = new Item("apple", fruits, 1.00, 0.2, 100);
    }

    @Test
    public void testEmptyCartBillIsZero() {
        CheckoutSession session = new CheckoutSession(cashier, customer);
        assertEquals(0.0, session.computeBill(), 0.001);
    }

    @Test
    public void testBillWithoutDiscounts() {
        CheckoutSession session = new CheckoutSession(cashier, customer);
        session.scanItem(milk, 2);    // 5.00€
        session.scanItem(apple, 3);   // 3.00€
        // Plan normal = pas de remise
        assertEquals(8.0, session.computeBill(), 0.001);
    }

    @Test
    public void testBillWithCategoryDiscount() {
        // Remise 10% sur les fruits
        fruits.setPricingPolicy(new PercentagePolicy(0.10));
        CheckoutSession session = new CheckoutSession(cashier, customer);
        session.scanItem(milk, 2);    // 5.00€
        session.scanItem(apple, 3);   // 3.00€ × 0.9 = 2.70€
        assertEquals(7.70, session.computeBill(), 0.001);
    }

    @Test
    public void testBillWithPrimePlanBelowThreshold() {
        customer.setPlan(new PrimePlan());
        CheckoutSession session = new CheckoutSession(cashier, customer);
        session.scanItem(milk, 2);    // 5€, en dessous du seuil prime
        // Prime n'applique pas la remise (< 50€)
        assertEquals(5.0, session.computeBill(), 0.001);
    }

    @Test
    public void testBillWithPrimePlanAboveThreshold() {
        customer.setPlan(new PrimePlan());
        CheckoutSession session = new CheckoutSession(cashier, customer);
        session.scanItem(milk, 30);   // 75€, déclenche prime -20%
        assertEquals(60.0, session.computeBill(), 0.001);
    }

    @Test
    public void testBillCombinesCategoryAndPlanDiscounts() {
        // 10% sur les fruits + plan prime
        fruits.setPricingPolicy(new PercentagePolicy(0.10));
        customer.setPlan(new PrimePlan());
        CheckoutSession session = new CheckoutSession(cashier, customer);
        session.scanItem(apple, 60);  // 60 × 1.00 × 0.9 = 54€, donc prime s'applique
        // 54 × 0.8 = 43.20€
        assertEquals(43.20, session.computeBill(), 0.001);
    }

    @Test(expected = IllegalStateException.class)
    public void testScanAfterCloseThrows() {
        CheckoutSession session = new CheckoutSession(cashier, customer);
        session.close();
        session.scanItem(milk, 1);  // doit lancer IllegalStateException
    }
}