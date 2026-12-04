
package com.pluralsight.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void newOrderIsEmpty() {

        Order order = new Order();

        assertTrue(order.isEmpty());
        assertEquals(0, order.getTotalQuantity());
        assertEquals(0, order.getLines().size());
    }

    @Test
    void addItemsToOrder() {

        Order order = new Order();

        order.addItem(
                new Drink(DrinkFlavor.SPRITE, Size.MEDIUM), 2);

        order.addItem(
                new Side(SideType.SAMBUSA), 1);

        assertFalse(order.isEmpty());
        assertEquals(2, order.getLines().size());
        assertEquals(3, order.getTotalQuantity());
    }

    @Test
    void changeItemQuantity() {

        Order order = new Order();

        order.addItem(new Side(SideType.SAMBUSA), 1);

        order.changeQuantity(0, 4);

        assertEquals(4, order.getLines().get(0).getQuantity());
        assertEquals(4, order.getTotalQuantity());
    }

    @Test
    void replaceItemKeepsQuantity() {

        Order order = new Order();

        order.addItem(
                new Drink(DrinkFlavor.SPRITE, Size.MEDIUM), 2);

        Drink replacement =
                new Drink(DrinkFlavor.FANTA, Size.LARGE);

        order.replaceItem(0, replacement);

        OrderLine line = order.getLines().get(0);

        assertEquals("Large Fanta",
                line.getItem().getDescription());

        assertEquals(2, line.getQuantity());
    }

    @Test
    void removeItem() {

        Order order = new Order();

        order.addItem(new Side(SideType.SAMBUSA), 2);

        order.removeItem(0);

        assertTrue(order.isEmpty());
        assertEquals(0, order.getTotalQuantity());
    }

    @Test
    void duplicatedItemsHaveIndependentQuantities() {

        Order order = new Order();

        order.addItem(
                new Drink(DrinkFlavor.SPRITE, Size.MEDIUM), 2);

        OrderLine original = order.getLines().get(0);

        order.addItem(
                original.getItem(), original.getQuantity());

        order.changeQuantity(1, 5);

        assertEquals(2, order.getLines().get(0).getQuantity());
        assertEquals(5, order.getLines().get(1).getQuantity());
        assertEquals(7, order.getTotalQuantity());
    }

    @Test
    void rejectInvalidQuantity() {

        Order order = new Order();

        Side side = new Side(SideType.SAMBUSA);

        assertThrows(IllegalArgumentException.class, () ->
                order.addItem(side, 0));

        assertThrows(IllegalArgumentException.class, () ->
                order.addItem(side, -1));

        assertTrue(order.isEmpty());

        order.addItem(side, 2);

        assertThrows(IllegalArgumentException.class, () ->
                order.changeQuantity(0, 0));

        assertEquals(2, order.getTotalQuantity());
    }

    @Test
    void rejectInvalidItemIndex() {

        Order order = new Order();

        assertThrows(IllegalArgumentException.class, () ->
                order.removeItem(0));

        assertThrows(IllegalArgumentException.class, () ->
                order.changeQuantity(-1, 2));

        assertThrows(IllegalArgumentException.class, () ->
                order.replaceItem(0,
                        new Side(SideType.SAMBUSA)));
    }

    @Test
    void protectOrderLinesFromOutsideChanges() {

        Order order = new Order();

        order.addItem(new Side(SideType.SAMBUSA), 1);

        assertThrows(UnsupportedOperationException.class, () ->
                order.getLines().clear());

        assertEquals(1, order.getLines().size());
    }

    @Test
    void rejectMissingItem() {

        Order order = new Order();

        assertThrows(IllegalArgumentException.class, () ->
                order.addItem(null, 1));

        assertTrue(order.isEmpty());
    }
}
