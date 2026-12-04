package com.pluralsight.ui.console;

import com.pluralsight.model.MenuItem;
import com.pluralsight.model.Order;
import com.pluralsight.model.OrderLine;

import com.pluralsight.service.OrderService;
import com.pluralsight.service.PricingService;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.util.NoSuchElementException;

public class ConsoleApp {

    private final ConsoleInput input;
    private final PricingService pricingService;
    private final PlatterMenu platterMenu;
    private final DrinkMenu drinkMenu;
    private final SideMenu sideMenu;
    private final OrderReviewMenu orderReviewMenu;
    private final OrderService orderService;
    private final ReceiptHistoryMenu receiptHistoryMenu;

    public ConsoleApp(ConsoleInput input,
                      PricingService pricingService,
                      PlatterMenu platterMenu,
                      DrinkMenu drinkMenu,
                      SideMenu sideMenu,
                      OrderReviewMenu orderReviewMenu,
                      OrderService orderService,
                      ReceiptHistoryMenu receiptHistoryMenu) {

        this.input = input;
        this.pricingService = pricingService;
        this.platterMenu = platterMenu;
        this.drinkMenu = drinkMenu;
        this.sideMenu = sideMenu;
        this.orderReviewMenu = orderReviewMenu;
        this.orderService = orderService;
        this.receiptHistoryMenu = receiptHistoryMenu;
    }

    // Keep displaying the home screen until the user exits
    public void run() {

        try {

            boolean running = true;

            while (running) {

                displayHomeScreen();

                int choice = input.readInt(
                        "Select an option: ", 0, 2);

                switch (choice) {

                    case 1:
                        startNewOrder();
                        break;

                    case 2:
                        receiptHistoryMenu.show();
                        break;

                    case 0:
                        running = false;
                        break;
                }
            }

        } catch (NoSuchElementException e) {

            System.out.println("\nInput closed.");
        }

        System.out.println("\nThank you for visiting Girar!");
    }

    private void displayHomeScreen() {

        System.out.println();
        System.out.println("================================");
        System.out.println("           GIRAR POS");
        System.out.println("================================");
        System.out.println("Welcome to Girar!");
        System.out.println();
        System.out.println("1. New Order");
        System.out.println("2. Receipt History");
        System.out.println("0. Exit");
        System.out.println();
    }

    // Start with a new empty order
    private void startNewOrder() {

        Order order = new Order();

        boolean ordering = true;

        while (ordering) {

            displayOrderScreen(order);

            int choice = input.readInt(
                    "Select an option: ", 0, 5);

            switch (choice) {

                case 1:
                    platterMenu.show(order);
                    break;

                case 2:
                    addItem(order, drinkMenu.buildDrink());
                    break;

                case 3:
                    addItem(order, sideMenu.buildSide());
                    break;

                case 4:
                    orderReviewMenu.show(order);
                    break;

                case 5:
                    if (checkout(order)) {
                        ordering = false;
                    }
                    break;

                case 0:
                    if (confirmCancellation()) {

                        ordering = false;

                        System.out.println("\nOrder cancelled.");
                    }
                    break;
            }
        }
    }

    private void displayOrderScreen(Order order) {

        System.out.println();
        System.out.println("================================");
        System.out.println("           NEW ORDER");
        System.out.println("================================");

        displayCurrentItems(order);

        System.out.println("Items: "
                + order.getTotalQuantity());

        System.out.println("Order Total: $"
                + pricingService.calculateTotal(order));

        System.out.println();
        System.out.println("1. Add Platter");
        System.out.println("2. Add Drink");
        System.out.println("3. Add Side");
        System.out.println("4. Review Order");
        System.out.println("5. Checkout");
        System.out.println("0. Cancel Order");
        System.out.println();
    }

    // Show order lines in the order they were added
    private void displayCurrentItems(Order order) {

        if (order.isEmpty()) {
            System.out.println("No items added yet.");
        } else {
            for (OrderLine line : order.getLines()) {

                System.out.println(line.getQuantity() + " x "
                        + line.getItem().getDescription()
                        + " - $" + pricingService.calculateLineTotal(line));
            }
        }

        System.out.println("--------------------------------");
    }

    // Confirm the drink or side before adding it
    private void addItem(Order order, MenuItem item) {

        if (item == null) {

            System.out.println("\nItem cancelled.");
            return;
        }

        int quantity = input.readInt(
                "\nEnter quantity (0 to cancel): ", 0, 99);

        if (quantity == 0) {

            System.out.println("\nItem cancelled.");
            return;
        }

        OrderLine line = new OrderLine(item, quantity);

        displayItemSummary(line);

        if (confirmItem()) {

            order.addItem(item, quantity);

            System.out.println("\n" + item.getName()
                    + " added to your order.");

        } else {

            System.out.println("\nItem cancelled.");
        }
    }

    private void displayItemSummary(OrderLine line) {

        System.out.println("\n--- REVIEW ITEM ---");

        System.out.println(
                line.getItem().getDescription());

        OrderLine singleItem = new OrderLine(
                line.getItem(), 1);

        System.out.println("Unit Price: $"
                + pricingService.calculateLineTotal(singleItem));

        System.out.println("Quantity: "
                + line.getQuantity());

        System.out.println("Subtotal: $"
                + pricingService.calculateLineTotal(line));
    }

    private boolean confirmItem() {

        System.out.println("\nAdd this item to your order?");
        System.out.println("1. Yes");
        System.out.println("0. No");

        return input.readInt(
                "Select an option: ", 0, 1) == 1;
    }

    // Return true when the order is completed or cancelled
    private boolean checkout(Order order) {

        if (order.isEmpty()) {

            System.out.println(
                    "\nYour order is empty. Add an item first.");

            return false;
        }

        while (true) {

            System.out.println("\n--- CHECKOUT ---");

            orderReviewMenu.displaySummary(order);

            System.out.println("1. Confirm Order");
            System.out.println("2. Cancel Order");
            System.out.println("0. Back to Order");

            int choice = input.readInt(
                    "\nSelect an option: ", 0, 2);

            if (choice == 1) {
                return saveOrder(order);
            }

            if (choice == 0) {
                return false;
            }

            if (confirmCancellation()) {
                System.out.println("\nOrder cancelled.");
                return true;
            }
        }
    }

    // Save the receipt before completing the order
    private boolean saveOrder(Order order) {

        try {

            File receiptFile = orderService.checkout(order);

            System.out.println("\nOrder confirmed!");

            System.out.println("Total: $"
                    + pricingService.calculateTotal(order));

            System.out.println("Receipt saved: "
                    + receiptFile.getName());

            System.out.println("Location: "
                    + receiptFile.getAbsolutePath());

            return true;

        } catch (FileAlreadyExistsException e) {

            System.out.println(
                    "\nA receipt with this timestamp already exists.");

            System.out.println(
                    "Please try checkout again in a moment.");

        } catch (IOException e) {

            System.out.println("\nCould not save the receipt.");

            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("Your order has been preserved.");

        return false;
    }

    // Confirm before cancelling the order
    private boolean confirmCancellation() {

        System.out.println("\nCancel this order?");
        System.out.println("1. Yes");
        System.out.println("0. No");

        int choice = input.readInt(
                "Select an option: ", 0, 1);

        return choice == 1;
    }
}
