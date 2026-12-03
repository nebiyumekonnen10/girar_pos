
package com.pluralsight.ui.console;

import com.pluralsight.model.*;
import com.pluralsight.service.PricingService;

import java.util.List;

public class OrderReviewMenu {

    private final ConsoleInput input;
    private final PricingService pricingService;
    private final PlatterMenu platterMenu;
    private final DrinkMenu drinkMenu;
    private final SideMenu sideMenu;

    public OrderReviewMenu(ConsoleInput input,
                           PricingService pricingService,
                           PlatterMenu platterMenu,
                           DrinkMenu drinkMenu,
                           SideMenu sideMenu) {

        this.input = input;
        this.pricingService = pricingService;
        this.platterMenu = platterMenu;
        this.drinkMenu = drinkMenu;
        this.sideMenu = sideMenu;
    }

    // Keep reviewing until the customer goes back
    public void show(Order order) {

        while (!order.isEmpty()) {

            displaySummary(order);

            System.out.println("1. Edit Item");
            System.out.println("2. Remove Item");
            System.out.println("3. Change Quantity");
            System.out.println("4. Duplicate Item");
            System.out.println("0. Back to Order");

            int choice = input.readInt(
                    "\nSelect an option: ", 0, 4);

            switch (choice) {

                case 1:
                    editItem(order);
                    break;

                case 2:
                    removeItem(order);
                    break;

                case 3:
                    changeQuantity(order);
                    break;

                case 4:
                    duplicateItem(order);
                    break;

                case 0:
                    return;
            }
        }

        System.out.println("\nYour order is empty.");
    }

    // Display all items and the order total
    public void displaySummary(Order order) {

        System.out.println();
        System.out.println("================================");
        System.out.println("          ORDER REVIEW");
        System.out.println("================================");

        List<OrderLine> lines = order.getLines();

        if (lines.isEmpty()) {
            System.out.println("Your order is empty.");
        }

        for (int i = 0; i < lines.size(); i++) {

            System.out.print((i + 1) + ". ");

            displayItemDetails(lines.get(i));

            System.out.println();
        }

        System.out.println("--------------------------------");
        System.out.println("Order Lines: " + lines.size());

        System.out.println("Total Items: "
                + order.getTotalQuantity());

        System.out.println("Order Total: $"
                + pricingService.calculateTotal(order));

        System.out.println("--------------------------------");
        System.out.println();
    }

    // Display the details and subtotal of one item
    private void displayItemDetails(OrderLine line) {

        MenuItem item = line.getItem();

        if (item instanceof Platter) {

            displayPlatterDetails((Platter) item);

        } else {

            System.out.println(item.getDescription());
        }

        OrderLine singleItem = new OrderLine(item, 1);

        System.out.println("   " + line.getQuantity()
                + " x $"
                + pricingService.calculateLineTotal(singleItem)
                + " = $"
                + pricingService.calculateLineTotal(line));
    }

    private void displayPlatterDetails(Platter platter) {

        System.out.println(platter.getSize().getDisplayName()
                + " " + platter.getName());

        System.out.println("   Preparation: "
                + platter.getPreparation().getDisplayName());

        for (Topping topping : platter.getToppings()) {

            String extra = topping.isExtra() ? "Extra " : "";

            System.out.println("   - " + extra
                    + topping.getIngredient().getDisplayName());
        }
    }

    // Convert the menu number to an order line index
    private int selectItem(Order order) {

        int choice = input.readInt(
                "\nSelect an item (0 to cancel): ",
                0, order.getLines().size());

        return choice - 1;
    }

    // Replace an item without changing its quantity
    private void editItem(Order order) {

        int index = selectItem(order);

        if (index == -1) {
            return;
        }

        OrderLine original = order.getLines().get(index);

        System.out.println("\n--- CURRENT ITEM ---");

        displayItemDetails(original);

        MenuItem replacement =
                buildReplacement(original.getItem());

        if (replacement == null) {

            System.out.println("\nEdit cancelled.");
            return;
        }

        OrderLine updated = new OrderLine(
                replacement, original.getQuantity());

        System.out.println("\n--- REVIEW UPDATED ITEM ---");

        displayItemDetails(updated);

        if (confirm("Save these changes?")) {

            order.replaceItem(index, replacement);

            System.out.println("\nItem updated.");

        } else {

            System.out.println("\nEdit cancelled.");
        }
    }

    // Use the correct menu to rebuild the selected item
    private MenuItem buildReplacement(MenuItem item) {

        if (item instanceof Platter) {
            return platterMenu.buildPlatter();
        }

        if (item instanceof Drink) {
            return drinkMenu.buildDrink();
        }

        if (item instanceof Side) {
            return sideMenu.buildSide();
        }

        throw new IllegalArgumentException(
                "Unsupported menu item");
    }

    // Remove the selected item after confirmation
    private void removeItem(Order order) {

        int index = selectItem(order);

        if (index == -1) {
            return;
        }

        System.out.println("\n--- REMOVE ITEM ---");

        displayItemDetails(order.getLines().get(index));

        if (confirm("Remove this item?")) {

            order.removeItem(index);

            System.out.println("\nItem removed.");

        } else {

            System.out.println("\nRemoval cancelled.");
        }
    }

    // Update the quantity without changing the item
    private void changeQuantity(Order order) {

        int index = selectItem(order);

        if (index == -1) {
            return;
        }

        OrderLine original = order.getLines().get(index);

        System.out.println("\nCurrent quantity: "
                + original.getQuantity());

        int quantity = input.readInt(
                "Enter new quantity (0 to cancel): ", 0, 99);

        if (quantity == 0) {

            System.out.println("\nQuantity change cancelled.");
            return;
        }

        OrderLine updated = new OrderLine(
                original.getItem(), quantity);

        System.out.println("\n--- REVIEW NEW QUANTITY ---");

        displayItemDetails(updated);

        if (confirm("Save the new quantity?")) {

            order.changeQuantity(index, quantity);

            System.out.println("\nQuantity updated.");

        } else {

            System.out.println("\nQuantity change cancelled.");
        }
    }

    // Add another order line with the same selections
    private void duplicateItem(Order order) {

        int index = selectItem(order);

        if (index == -1) {
            return;
        }

        OrderLine original = order.getLines().get(index);

        System.out.println("\n--- DUPLICATE ITEM ---");

        displayItemDetails(original);

        if (confirm("Duplicate this item and quantity?")) {

            order.addItem(
                    original.getItem(),
                    original.getQuantity());

            System.out.println("\nItem duplicated.");

        } else {

            System.out.println("\nDuplication cancelled.");
        }
    }

    // Ask for confirmation before changing the order
    private boolean confirm(String message) {

        System.out.println("\n" + message);
        System.out.println("1. Yes");
        System.out.println("0. No");

        return input.readInt(
                "Select an option: ", 0, 1) == 1;
    }
}
