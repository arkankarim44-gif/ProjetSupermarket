package com.supermarket;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.supermarket.core.Supermarket;

/**
 * Unit test for simple App.
 */
public class AppTest 
{
    /**
     * Rigorous Test :-)
     */
    @Test
    public void shouldAnswerWithTrue()
    {
        assertTrue( true );
    }
    // Test que la "spec" Supermarket compile et que les stubs répondent
    @Test
    public void testSupermarketStubs()
    {
        System.out.println("\n=== Test stubs Supermarket ===");
        Supermarket market = new Supermarket();
        market.setup();
        market.login("ceo", "123456789");
        market.addItem("milk", "dairy", 2.50, 1.0, 100);
        market.startCheckout("test_customer");
        market.scanItem("milk", 2);
        double bill = market.computeBill();
        market.pay("1234", "5678");
        market.showRevenue();
    }
}
