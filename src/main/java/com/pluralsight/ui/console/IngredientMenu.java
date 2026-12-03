package com.pluralsight.ui.console;

import com.pluralsight.model.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class IngredientMenu {

    private final ConsoleInput input;
    private final PricingConfig pricing;

    public IngredientMenu(ConsoleInput input,
                          PricingConfig pricing) {

        this.input = input;
        this.pricing = pricing;
    }

    // Let the customer select ingredients from each category
    public List<Topping> selectIngredients(PlatterType type,
                                           Size size) {

        List<Topping> toppings = new ArrayList<>();

        for (ToppingCategory category : ToppingCategory.values()) {

            List<Ingredient> available =
                    getAvailableIngredients(type, category);

            if (available.isEmpty()) {
                continue;
            }

            if (!selectCategory(type, size, category,
                    available, toppings)) {

                return null;
            }
        }

        return toppings;
    }

    // Find the ingredients available for this platter
    private List<Ingredient> getAvailableIngredients(
            PlatterType type, ToppingCategory category) {

        List<Ingredient> available = new ArrayList<>();

        for (Ingredient ingredient : Ingredient.values()) {

            if (ingredient.getCategory() != category) {
                continue;
            }

            if (type == PlatterType.VEGETARIAN
                    && !ingredient.isFastingFriendly()) {
                continue;
            }

            available.add(ingredient);
        }

        return available;
    }

    // Allow multiple selections from the same category
    private boolean selectCategory(
            PlatterType type, Size size,
            ToppingCategory category,
            List<Ingredient> available,
            List<Topping> toppings) {

        while (true) {

            displayCategory(category, size, available, toppings);

            int cancelOption = available.size() + 1;

            int choice = input.readInt(
                    "Select an ingredient: ", 0, cancelOption);

            if (choice == 0) {
                return true;
            }

            if (choice == cancelOption) {
                return false;
            }

            Ingredient ingredient = available.get(choice - 1);

            if (isSelected(ingredient, toppings)) {

                System.out.println(
                        "\nThis ingredient is already selected.");

                continue;
            }

            int extraChoice = selectExtra(ingredient, size);

            if (extraChoice == 2) {
                return false;
            }

            boolean extra = extraChoice == 1;

            toppings.add(new Topping(ingredient, extra));

            System.out.println("\n"
                    + ingredient.getDisplayName()
                    + (extra ? " with extra portion" : "")
                    + " added.");

            displayRunningTotal(type, size, toppings);
        }
    }

    // Display the ingredients and prices
    private void displayCategory(
            ToppingCategory category, Size size,
            List<Ingredient> available,
            List<Topping> toppings) {

        System.out.println("\n--- SELECT "
                + category.getDisplayName() + " ---");

        for (int i = 0; i < available.size(); i++) {

            Ingredient ingredient = available.get(i);

            String selected = isSelected(ingredient, toppings)
                    ? " [Selected]" : "";

            System.out.println((i + 1) + ". "
                    + ingredient.getDisplayName()
                    + " - $" + getStandardPrice(category, size)
                    + selected);
        }

        System.out.println("0. Continue");

        System.out.println((available.size() + 1)
                + ". Cancel Platter");
    }

    private boolean isSelected(Ingredient ingredient,
                               List<Topping> toppings) {

        for (Topping topping : toppings) {

            if (topping.getIngredient() == ingredient) {
                return true;
            }
        }

        return false;
    }

    // Ask whether the customer wants an extra portion
    private int selectExtra(Ingredient ingredient, Size size) {

        ToppingCategory category = ingredient.getCategory();

        if (category == ToppingCategory.CONDIMENT
                || category == ToppingCategory.INCLUDED_SIDE) {
            return 0;
        }

        System.out.println("\nExtra "
                + ingredient.getDisplayName() + "?");

        System.out.println("1. Yes (+$"
                + getExtraPrice(category, size) + ")");

        System.out.println("0. No");
        System.out.println("2. Cancel Platter");

        return input.readInt(
                "Select an option: ", 0, 2);
    }

    private BigDecimal getStandardPrice(
            ToppingCategory category, Size size) {

        switch (category) {

            case MEAT:
                return pricing.getMeatPrice(size);

            case PREMIUM:
                return pricing.getPremiumPrice(size);

            default:
                return new BigDecimal("0.00");
        }
    }

    private BigDecimal getExtraPrice(
            ToppingCategory category, Size size) {

        switch (category) {

            case MEAT:
                return pricing.getExtraMeatPrice(size);

            case PREMIUM:
                return pricing.getExtraPremiumPrice(size);

            default:
                return new BigDecimal("0.00");
        }
    }

    // Display the current price before preparation is selected
    private void displayRunningTotal(
            PlatterType type, Size size,
            List<Topping> toppings) {

        Platter preview = new Platter(
                type, size, toppings, Preparation.REGULAR);

        System.out.println("Current Platter Total: $"
                + preview.calculatePrice(pricing));
    }
}