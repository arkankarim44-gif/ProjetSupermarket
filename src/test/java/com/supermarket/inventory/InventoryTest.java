package com.supermarket.inventory;

import com.supermarket.model.Category;
import com.supermarket.model.Item;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class InventoryTest {

    private Inventory inventory;
    private Item milk;
    private TestObserver observer;

    // Observer "espion" pour vérifier qu'il est bien notifié
    private static class TestObserver implements StockObserver {
        int notifications = 0;
        Item lastItem = null;
        int lastStock = -1;

        @Override
        public void onLowStock(Item item, int currentStock) {
            notifications++;
            lastItem = item;
            lastStock = currentStock;
        }
    }

    @Before
    public void setUp() {
        inventory = new Inventory();
        Category dairy = new Category("dairy");
        milk = new Item("milk", dairy, 2.5, 1.0, 10);
        observer = new TestObserver();
        inventory.registerObserver(observer);
    }

    @Test
    public void testDecreaseStockReducesStock() {
        inventory.decreaseStock(milk, 3);
        assertEquals(7, milk.getStock());
    }

    @Test
    public void testNoNotificationWhenAboveThreshold() {
        inventory.setThreshold(milk, 5);
        inventory.decreaseStock(milk, 3);  // 10 -> 7, au-dessus du seuil 5
        assertEquals(0, observer.notifications);
    }

    @Test
    public void testNotificationWhenBelowThreshold() {
        inventory.setThreshold(milk, 5);
        inventory.decreaseStock(milk, 7);  // 10 -> 3, sous le seuil 5
        assertEquals(1, observer.notifications);
        assertEquals(milk, observer.lastItem);
        assertEquals(3, observer.lastStock);
    }

    @Test
    public void testNoNotificationWhenNoThresholdSet() {
        // Aucun seuil défini : pas de surveillance
        inventory.decreaseStock(milk, 9);  // 10 -> 1
        assertEquals(0, observer.notifications);
    }

    @Test
    public void testIncreaseStockRestoresStock() {
        inventory.decreaseStock(milk, 5);   // 10 -> 5
        inventory.increaseStock(milk, 10);  // 5 -> 15
        assertEquals(15, milk.getStock());
    }

    @Test
    public void testMultipleObserversAreNotified() {
        TestObserver observer2 = new TestObserver();
        inventory.registerObserver(observer2);
        inventory.setThreshold(milk, 8);
        inventory.decreaseStock(milk, 5);  // 10 -> 5, sous 8
        assertEquals(1, observer.notifications);
        assertEquals(1, observer2.notifications);
    }
}