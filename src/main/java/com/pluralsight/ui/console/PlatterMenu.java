
package com.pluralsight.ui.console;

import com.pluralsight.model.*;
import com.pluralsight.service.PricingService;

import java.util.List;

public class PlatterMenu {

    private final ConsoleInput input;
    private final PricingConfig pricing;
    private final PricingService pricingService;
    private final IngredientMenu ingredientMenu;
    private final SignatureCustomizationMenu customizationMenu;

    public PlatterMenu(ConsoleInput input,
                       PricingConfig pricing,
                       PricingService pricingService,
                       IngredientMenu ingredientMenu,
                       SignatureCustomizationMenu customizationMenu) {

        this.input = input;
        this.pricing = pricing;
        this.pricingService = pricingService;
        this.ingredientMenu = ingredientMenu;
        this.customizationMenu = customizationMenu;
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

    // Select a custom or signature platter
    public Platter buildPlatter() {

        PlatterType[] types = PlatterType.values();

        int choice = selectPlatterChoice(types);

        if (choice == 0) {
            return null;
        }

        if (choice == types.length + 1) {
            return selectSignaturePlatter();
        }

        PlatterType type = types[choice - 1];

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

    private int selectPlatterChoice(PlatterType[] types) {

        System.out.println("\n--- SELECT PLATTER ---");

        for (int i = 0; i < types.length; i++) {

            System.out.println((i + 1) + ". "
                    + types[i].getDisplayName());
        }

        int signatureOption = types.length + 1;

        System.out.println(
                signatureOption + ". Signature Platters");

        System.out.println("0. Cancel Platter");

        return input.readInt(
                "Select a platter: ", 0, signatureOption);
    }

    // Load the recipe and allow customization
    private Platter selectSignaturePlatter() {

        SignatureRecipe[] recipes = SignatureRecipe.values();

        System.out.println("\n--- SIGNATURE PLATTERS ---");

        for (int i = 0; i < recipes.length; i++) {

            Platter platter = recipes[i].createPlatter();

            System.out.println((i + 1) + ". "
                    + recipes[i].getDisplayName()
                    + " - $" + platter.calculatePrice(pricing));
        }

        System.out.println("0. Cancel Platter");

        int choice = input.readInt(
                "Select a signature platter: ",
                0, recipes.length);

        if (choice == 0) {
            return null;
        }

        Platter platter = recipes[choice - 1].createPlatter();

        return customizationMenu.show(platter);
    }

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

        System.out.println(
                "\nAdd this platter to your order?");

        System.out.println("1. Yes");
        System.out.println("0. No");

        return input.readInt(
                "Select an option: ", 0, 1) == 1;
    }
}
