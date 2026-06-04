package com.supermarket.payment;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class BankCardTest {

    private BankCard card;

    @Before
    public void setUp() {
        card = new BankCard("1234", "0000", 100.0);
    }

    @Test
    public void testCheckPinCorrect() {
        assertTrue(card.checkPin("0000"));
    }

    @Test
    public void testCheckPinIncorrect() {
        assertFalse(card.checkPin("1111"));
        assertFalse(card.checkPin(""));
        assertFalse(card.checkPin("00000"));
    }

    @Test
    public void testDebitReducesBalance() {
        card.debit(30.0);
        assertEquals(70.0, card.getBalance(), 0.001);
    }

    @Test
    public void testCreditIncreasesBalance() {
        card.credit(50.0);
        assertEquals(150.0, card.getBalance(), 0.001);
    }
}
