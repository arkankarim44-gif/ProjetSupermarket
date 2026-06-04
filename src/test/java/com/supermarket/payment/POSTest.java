package com.supermarket.payment;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class POSTest {

    private TAS tas;
    private POS pos;
    private BankCard card;

    @Before
    public void setUp() {
        tas = new TAS();
        pos = new POS(tas);
        card = new BankCard("1234", "0000", 100.0);
        tas.registerCard(card);
    }

    @Test
    public void testSuccessfulPayment() {
        PaymentResult result = pos.processPayment("1234", "0000", 50.0);
        assertEquals(PaymentResult.SUCCESS, result);
        assertEquals(50.0, card.getBalance(), 0.001);
    }

    @Test
    public void testInsufficientFundsReturnsCorrectError() {
        PaymentResult result = pos.processPayment("1234", "0000", 200.0);
        assertEquals(PaymentResult.INSUFFICIENT_FUNDS, result);
        // Le solde ne doit PAS avoir bougé
        assertEquals(100.0, card.getBalance(), 0.001);
    }

    @Test
    public void testWrongPinReturnsCorrectError() {
        PaymentResult result = pos.processPayment("1234", "9999", 50.0);
        assertEquals(PaymentResult.PIN_WRONG, result);
        // Pas de débit en cas de mauvais PIN
        assertEquals(100.0, card.getBalance(), 0.001);
    }

    @Test
    public void testUnknownCardReturnsAuthDenied() {
        PaymentResult result = pos.processPayment("9999", "0000", 50.0);
        assertEquals(PaymentResult.AUTH_DENIED, result);
    }

    @Test
    public void testSimulatePaymentOverridesNormalLogic() {
        pos.simulateNextPayment(PaymentResult.INSUFFICIENT_FUNDS);
        // Même si la transaction serait normalement OK, le résultat est forcé
        PaymentResult result = pos.processPayment("1234", "0000", 10.0);
        assertEquals(PaymentResult.INSUFFICIENT_FUNDS, result);
        // Le solde ne bouge pas en simulation
        assertEquals(100.0, card.getBalance(), 0.001);
    }

    @Test
    public void testSimulateAffectsOnlyNextPayment() {
        pos.simulateNextPayment(PaymentResult.PIN_WRONG);
        pos.processPayment("1234", "0000", 10.0);  // forcé à PIN_WRONG
        // Le paiement suivant doit redevenir normal
        PaymentResult result = pos.processPayment("1234", "0000", 10.0);
        assertEquals(PaymentResult.SUCCESS, result);
    }
}
