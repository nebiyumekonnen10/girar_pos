package com.pluralsight.model;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Platter extends MenuItem {

    private final PlatterType type;
    private final Size size;
    private final List<Topping> toppings;
    private final Preparation preparation;

    public Platter(PlatterType type, Size size,
                   List<Topping> toppings, Preparation preparation) {

        super(getPlatterName(type));

        // Make sure all the required selections are made
        if (size == null || preparation == null || toppings == null) {
            throw new IllegalArgumentException("Missing platter selection");
        }

        validateToppings(type, toppings);

        this.type = type;
        this.size = size;
        this.toppings = List.copyOf(toppings);
        this.preparation = preparation;
    }

    private static String getPlatterName(PlatterType type) {

        if (type == null) {
            throw new IllegalArgumentException("Select a platter type");
        }

        return type.getDisplayName();
    }

    private void validateToppings(PlatterType type, List<Topping> toppings) {

        Set<Ingredient> selectedIngredients = new HashSet<>();

        for (Topping topping : toppings) {

            if (topping == null) {
                throw new IllegalArgumentException("Invalid topping");
            }

            Ingredient ingredient = topping.getIngredient();

            // Don't allow the same ingredient twice
            if (!selectedIngredients.add(ingredient)) {
                throw new IllegalArgumentException(
                        ingredient.getDisplayName() + " is already selected");
            }

            // Only allow fasting friendly ingredients on vegetarian platters
            if (type == PlatterType.VEGETARIAN
                    && !ingredient.isFastingFriendly()) {

                throw new IllegalArgumentException(
                        ingredient.getDisplayName()
                                + " is not fasting friendly");
            }
        }
    }

    public PlatterType getType() {
        return type;
    }

    public Size getSize() {
        return size;
    }

    public List<Topping> getToppings() {
        return toppings;
    }

    public Preparation getPreparation() {
        return preparation;
    }

    // Calculate the total price of the platter
    @Override
    public BigDecimal calculatePrice(PricingConfig pricing) {

        if (pricing == null) {
            throw new IllegalArgumentException("Pricing is required");
        }

        BigDecimal total = pricing.getBasePrice(size);

        // Add the price of each selected topping
        for (Topping topping : toppings) {
            total = total.add(calculateToppingPrice(topping, pricing));
        }

        return total;
    }

    // Calculate the price of a topping and its extra portion
    private BigDecimal calculateToppingPrice(Topping topping,
                                             PricingConfig pricing) {

        BigDecimal price = BigDecimal.ZERO;

        if (topping.getCategory() == ToppingCategory.MEAT) {

            price = pricing.getMeatPrice(size);

            if (topping.isExtra()) {
                price = price.add(pricing.getExtraMeatPrice(size));
            }

        } else if (topping.getCategory() == ToppingCategory.PREMIUM) {

            price = pricing.getPremiumPrice(size);

            if (topping.isExtra()) {
                price = price.add(pricing.getExtraPremiumPrice(size));
            }
        }

        // Regular toppings, condiments and included sides are free
        return price;
    }

    @Override
    public String getDescription() {

        StringBuilder description = new StringBuilder();

        description.append(size.getDisplayName())
                .append(" ")
                .append(getName())
                .append(" | ")
                .append(preparation.getDisplayName());

        // Add the selected toppings to the description
        for (Topping topping : toppings) {

            description.append(" | ");

            if (topping.isExtra()) {
                description.append("Extra ");
            }

            description.append(
                    topping.getIngredient().getDisplayName());
        }

        return description.toString();
    }
}