package com.supermarket.model;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class CartTest {

    private Category dairy;
    private Category fruits;
    private Item milk;
    private Item apple;
    private Cart cart;

    @Before
    public void setUp() {
        dairy = new Category("dairy");
        fruits = new Category("fruits");
        milk = new Item("milk", dairy, 2.50, 1.0, 100);
        apple = new Item("apple", fruits, 0.80, 0.2, 50);
        cart = new Cart();
    }

    @Test
    public void testNewCartIsEmpty() {
        assertTrue(cart.isEmpty());
        assertEquals(0.0, cart.computeRawTotal(), 0.001);
        assertEquals(0.0, cart.computeTotalWeight(), 0.001);
    }

    @Test
    public void testAddItemIncreasesTotal() {
        cart.addItem(milk, 2);
        assertEquals(5.0, cart.computeRawTotal(), 0.001);
        assertEquals(2.0, cart.computeTotalWeight(), 0.001);
        assertFalse(cart.isEmpty());
    }

    @Test
    public void testAddSameItemTwiceAccumulates() {
        cart.addItem(milk, 2);
        cart.addItem(milk, 3);
        assertEquals(12.5, cart.computeRawTotal(), 0.001);
        assertEquals(5.0, cart.computeTotalWeight(), 0.001);
    }

    @Test
    public void testMultipleItemsTotal() {
        cart.addItem(milk, 2);
        cart.addItem(apple, 10);
        assertEquals(13.0, cart.computeRawTotal(), 0.001);
        assertEquals(4.0, cart.computeTotalWeight(), 0.001);
    }
}