package com.supermarket.payment;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class TASTest {

    private TAS tas;
    private BankCard card;

    @Before
    public void setUp() {
        tas = new TAS();
        card = new BankCard("1234", "0000", 100.0);
        tas.registerCard(card);
    }

    @Test
    public void testRegisterAndRetrieveCard() {
        assertTrue(tas.isCardRegistered("1234"));
        assertEquals(card, tas.getCard("1234"));
    }

    @Test
    public void testUnknownCardNotRegistered() {
        assertFalse(tas.isCardRegistered("0000"));
        assertNull(tas.getCard("0000"));
    }

    @Test
    public void testAuthorizeSuccessful() {
        PaymentResult result = tas.authorizeTransaction("1234", 50.0);
        assertEquals(PaymentResult.SUCCESS, result);
        assertEquals(50.0, card.getBalance(), 0.001);
    }

    @Test
    public void testAuthorizeInsufficientFunds() {
        PaymentResult result = tas.authorizeTransaction("1234", 200.0);
        assertEquals(PaymentResult.INSUFFICIENT_FUNDS, result);
        // Le solde ne doit pas être modifié
        assertEquals(100.0, card.getBalance(), 0.001);
    }

    @Test
    public void testAuthorizeUnknownCard() {
        PaymentResult result = tas.authorizeTransaction("9999", 10.0);
        assertEquals(PaymentResult.AUTH_DENIED, result);
    }
}