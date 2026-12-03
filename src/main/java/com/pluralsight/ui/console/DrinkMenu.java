package com.pluralsight.ui.console;

import com.pluralsight.model.Drink;
import com.pluralsight.model.DrinkFlavor;
import com.pluralsight.model.PricingConfig;
import com.pluralsight.model.Size;

public class DrinkMenu {

    private final ConsoleInput input;
    private final PricingConfig pricing;

    public DrinkMenu(ConsoleInput input, PricingConfig pricing) {

        this.input = input;
        this.pricing = pricing;
    }

    // Build a drink from the customer's selections
    public Drink buildDrink() {

        DrinkFlavor flavor = selectFlavor();

        if (flavor == null) {
            return null;
        }

        Size size = selectSize();

        if (size == null) {
            return null;
        }

        return new Drink(flavor, size);
    }

    // Display the available drink flavors
    private DrinkFlavor selectFlavor() {

        DrinkFlavor[] flavors = DrinkFlavor.values();

        System.out.println("\n--- SELECT DRINK ---");

        for (int i = 0; i < flavors.length; i++) {

            System.out.println((i + 1) + ". "
                    + flavors[i].getDisplayName());
        }

        System.out.println("0. Cancel Drink");

        int choice = input.readInt(
                "Select a drink: ", 0, flavors.length);

        if (choice == 0) {
            return null;
        }

        return flavors[choice - 1];
    }

    // Display the drink sizes and prices
    private Size selectSize() {

        Size[] sizes = Size.values();

        System.out.println("\n--- SELECT DRINK SIZE ---");

        for (int i = 0; i < sizes.length; i++) {

            System.out.println((i + 1) + ". "
                    + sizes[i].getDisplayName()
                    + " - $" + pricing.getDrinkPrice(sizes[i]));
        }

        System.out.println("0. Cancel Drink");

        int choice = input.readInt(
                "Select a size: ", 0, sizes.length);

        if (choice == 0) {
            return null;
        }

        return sizes[choice - 1];
    }
}