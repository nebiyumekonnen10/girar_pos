package com.pluralsight.model;

public final class OrderLine {

    private final MenuItem item;
    private final int quantity;

    public OrderLine(MenuItem item, int quantity) {

        // Make sure an item was selected
        if (item == null) {
            throw new IllegalArgumentException("Select an item");
        }

        // Quantity must be at least 1
        if (quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }
}