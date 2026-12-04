
package com.pluralsight.ui.console;

import com.pluralsight.model.*;

import java.util.ArrayList;
import java.util.List;

public class SignatureCustomizationMenu {

    private final ConsoleInput input;
    private final PricingConfig pricing;

    public SignatureCustomizationMenu(ConsoleInput input,
                                      PricingConfig pricing) {

        this.input = input;
        this.pricing = pricing;
    }

    // Start with the ingredients from the signature recipe
    public Platter show(Platter original) {

        PlatterType type = original.getType();
        Size size = original.getSize();
        Preparation preparation = original.getPreparation();

        List<Topping> toppings =
                new ArrayList<>(original.getToppings());

        while (true) {

            Platter preview = new Platter(
                    type, size, toppings, preparation);

            displayMenu(preview);

            int choice = input.readInt(
                    "Select an option: ", 0, 6);

            switch (choice) {

                case 1:
                    size = changeSize(size);
                    break;

                case 2:
                    addIngredient(type, toppings);
                    break;

                case 3:
                    removeIngredient(toppings);
                    break;

                case 4:
                    changeExtraPortion(toppings);
                    break;

                case 5:
                    preparation = changePreparation(preparation);
                    break;

                case 6:
                    return preview;

                case 0:
                    return null;
            }
        }
    }

    private void displayMenu(Platter platter) {

        System.out.println("\n--- CUSTOMIZE SIGNATURE ---");

        System.out.println(platter.getDescription());

        System.out.println("Current Price: $"
                + platter.calculatePrice(pricing));

        System.out.println();
        System.out.println("1. Change Size");
        System.out.println("2. Add Ingredient");
        System.out.println("3. Remove Ingredient");
        System.out.println("4. Change Extra Portion");
        System.out.println("5. Change Preparation");
        System.out.println("6. Finish");
        System.out.println("0. Cancel Platter");
    }

    private Size changeSize(Size currentSize) {

        Size[] sizes = Size.values();

        System.out.println("\n--- CHANGE SIZE ---");

        for (int i = 0; i < sizes.length; i++) {

            System.out.println((i + 1) + ". "
                    + sizes[i].getDisplayName()
                    + " - Base $" + pricing.getBasePrice(sizes[i]));
        }

        System.out.println("0. Back");

        int choice = input.readInt(
                "Select a size: ", 0, sizes.length);

        if (choice == 0) {
            return currentSize;
        }

        return sizes[choice - 1];
    }

    // Find ingredients that are not already selected
    private void addIngredient(PlatterType type,
                               List<Topping> toppings) {

        List<Ingredient> available = new ArrayList<>();

        for (Ingredient ingredient : Ingredient.values()) {

            if (type == PlatterType.VEGETARIAN
                    && !ingredient.isFastingFriendly()) {

                continue;
            }

            if (!isSelected(ingredient, toppings)) {

                available.add(ingredient);
            }
        }

        if (available.isEmpty()) {

            System.out.println("\nNo more ingredients available.");
            return;
        }

        System.out.println("\n--- ADD INGREDIENT ---");

        for (int i = 0; i < available.size(); i++) {

            System.out.println((i + 1) + ". "
                    + available.get(i).getDisplayName());
        }

        System.out.println("0. Back");

        int choice = input.readInt(
                "Select an ingredient: ", 0, available.size());

        if (choice == 0) {
            return;
        }

        Ingredient ingredient = available.get(choice - 1);

        toppings.add(new Topping(ingredient, false));

        System.out.println("\n"
                + ingredient.getDisplayName() + " added.");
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

    private void removeIngredient(List<Topping> toppings) {

        int index = selectTopping(toppings);

        if (index == -1) {
            return;
        }

        Topping removed = toppings.remove(index);

        System.out.println("\n"
                + removed.getIngredient().getDisplayName()
                + " removed.");
    }

    private void changeExtraPortion(List<Topping> toppings) {

        int index = selectTopping(toppings);

        if (index == -1) {
            return;
        }

        Topping topping = toppings.get(index);

        if (topping.getCategory() == ToppingCategory.CONDIMENT
                || topping.getCategory() == ToppingCategory.INCLUDED_SIDE) {

            System.out.println(
                    "\nExtra portions are not available for this ingredient.");

            return;
        }

        boolean extra = !topping.isExtra();

        toppings.set(index,
                new Topping(topping.getIngredient(), extra));

        if (extra) {

            System.out.println("\nExtra portion added.");

        } else {

            System.out.println("\nExtra portion removed.");
        }
    }

    private int selectTopping(List<Topping> toppings) {

        if (toppings.isEmpty()) {

            System.out.println("\nNo ingredients selected.");
            return -1;
        }

        System.out.println("\n--- SELECT INGREDIENT ---");

        for (int i = 0; i < toppings.size(); i++) {

            Topping topping = toppings.get(i);

            String extra = topping.isExtra() ? "Extra " : "";

            System.out.println((i + 1) + ". "
                    + extra
                    + topping.getIngredient().getDisplayName());
        }

        System.out.println("0. Back");

        return input.readInt(
                "Select an ingredient: ", 0, toppings.size()) - 1;
    }

    private Preparation changePreparation(
            Preparation currentPreparation) {

        Preparation[] options = Preparation.values();

        System.out.println("\n--- CHANGE PREPARATION ---");

        for (int i = 0; i < options.length; i++) {

            System.out.println((i + 1) + ". "
                    + options[i].getDisplayName());
        }

        System.out.println("0. Back");

        int choice = input.readInt(
                "Select preparation: ", 0, options.length);

        if (choice == 0) {
            return currentPreparation;
        }

        return options[choice - 1];
    }
}
