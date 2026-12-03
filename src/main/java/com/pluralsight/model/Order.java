package com.pluralsight.model;

import java.util.ArrayList;
import java.util.List;

public class Order {

    private final List<OrderLine> lines;

    public Order() {
        lines = new ArrayList<>();
    }

    // Add an item to the order
    public void addItem(MenuItem item, int quantity) {
        lines.add(new OrderLine(item, quantity));
    }

    // Replace the item but keep the same quantity
    public void replaceItem(int index, MenuItem item) {

        validateIndex(index);

        OrderLine currentLine = lines.get(index);

        lines.set(index, new OrderLine(
                item, currentLine.getQuantity()
        ));
    }

    // Remove an item from the order
    public void removeItem(int index) {

        validateIndex(index);

        lines.remove(index);
    }

    // Change the quantity of an existing item
    public void changeQuantity(int index, int quantity) {

        validateIndex(index);

        OrderLine currentLine = lines.get(index);

        lines.set(index, new OrderLine(
                currentLine.getItem(), quantity
        ));
    }

    public List<OrderLine> getLines() {
        return List.copyOf(lines);
    }

    public int getTotalQuantity() {

        int total = 0;

        for (OrderLine line : lines) {
            total += line.getQuantity();
        }

        return total;
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    // Make sure the selected item exists
    private void validateIndex(int index) {

        if (index < 0 || index >= lines.size()) {
            throw new IllegalArgumentException("Invalid item selection");
        }
    }
}