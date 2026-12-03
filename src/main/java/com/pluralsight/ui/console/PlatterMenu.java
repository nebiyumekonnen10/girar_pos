package com.pluralsight.ui.console;

import com.pluralsight.model.*;
import com.pluralsight.service.PricingService;

import java.util.List;

public class PlatterMenu {

    private final ConsoleInput input;
    private final PricingConfig pricing;
    private final PricingService pricingService;
    private final IngredientMenu ingredientMenu;

    public PlatterMenu(ConsoleInput input,
                       PricingConfig pricing,
                       PricingService pricingService,
                       IngredientMenu ingredientMenu) {

        this.input = input;
        this.pricing = pricing;
        this.pricingService = pricingService;
        this.ingredientMenu = ingredientMenu;
    }

    // Build a platter and add it after confirmation
    public void show(Order order) {

        Platter platter = buildPlatter();

        if (platter == null) {
            System.out.println("\nPlatter cancelled.");
            return;
        }

        int quantity = input.readInt(
                "\nEnter quantity (0 to cancel): ", 0, 99);

        if (quantity == 0) {
            System.out.println("\nPlatter cancelled.");
            return;
        }

        OrderLine line = new OrderLine(platter, quantity);

        displaySummary(line);

        if (confirmPlatter()) {

            order.addItem(platter, quantity);

            System.out.println(
                    "\nPlatter added to your order.");

        } else {

            System.out.println("\nPlatter cancelled.");
        }
    }

    // Build the platter from the customer's selections
    public Platter buildPlatter() {

        PlatterType type = selectPlatterType();

        if (type == null) {
            return null;
        }

        Size size = selectSize();

        if (size == null) {
            return null;
        }

        List<Topping> toppings =
                ingredientMenu.selectIngredients(type, size);

        if (toppings == null) {
            return null;
        }

        Preparation preparation = selectPreparation();

        if (preparation == null) {
            return null;
        }

        return new Platter(
                type, size, toppings, preparation);
    }

    // Display the available platter types
    private PlatterType selectPlatterType() {

        PlatterType[] types = PlatterType.values();

        System.out.println("\n--- SELECT PLATTER ---");

        for (int i = 0; i < types.length; i++) {

            System.out.println((i + 1) + ". "
                    + types[i].getDisplayName());
        }

        System.out.println("0. Cancel Platter");

        int choice = input.readInt(
                "Select a platter: ", 0, types.length);

        if (choice == 0) {
            return null;
        }

        return types[choice - 1];
    }

    // Display the sizes and their base prices
    private Size selectSize() {

        Size[] sizes = Size.values();

        System.out.println("\n--- SELECT SIZE ---");

        for (int i = 0; i < sizes.length; i++) {

            System.out.println((i + 1) + ". "
                    + sizes[i].getDisplayName()
                    + " - $" + pricing.getBasePrice(sizes[i]));
        }

        System.out.println("0. Cancel Platter");

        int choice = input.readInt(
                "Select a size: ", 0, sizes.length);

        if (choice == 0) {
            return null;
        }

        return sizes[choice - 1];
    }

    // Choose the preparation style
    private Preparation selectPreparation() {

        Preparation[] options = Preparation.values();

        System.out.println("\n--- SELECT PREPARATION ---");

        for (int i = 0; i < options.length; i++) {

            System.out.println((i + 1) + ". "
                    + options[i].getDisplayName());
        }

        System.out.println("0. Cancel Platter");

        int choice = input.readInt(
                "Select preparation: ", 0, options.length);

        if (choice == 0) {
            return null;
        }

        return options[choice - 1];
    }

    // Display the completed platter before adding it
    private void displaySummary(OrderLine line) {

        System.out.println("\n--- REVIEW PLATTER ---");

        System.out.println(
                line.getItem().getDescription());

        System.out.println("Unit Price: $"
                + line.getItem().calculatePrice(pricing));

        System.out.println("Quantity: "
                + line.getQuantity());

        System.out.println("Subtotal: $"
                + pricingService.calculateLineTotal(line));
    }

    private boolean confirmPlatter() {

        System.out.println("\nAdd this platter to your order?");
        System.out.println("1. Yes");
        System.out.println("0. No");

        return input.readInt(
                "Select an option: ", 0, 1) == 1;
    }
}