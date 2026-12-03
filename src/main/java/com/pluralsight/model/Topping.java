package com.pluralsight.model;

public class Topping {

    private final Ingredient ingredient;
    private final boolean extra;

    public Topping(Ingredient ingredient, boolean extra) {

        // Make sure an ingredient was selected
        if (ingredient == null) {
            throw new IllegalArgumentException("Select an ingredient");
        }

        // Condiments and included sides cannot have extras
        if (extra && (ingredient.getCategory() == ToppingCategory.CONDIMENT
                || ingredient.getCategory() == ToppingCategory.INCLUDED_SIDE)) {
            throw new IllegalArgumentException("Extra portion is not available");
        }

        this.ingredient = ingredient;
        this.extra = extra;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public ToppingCategory getCategory() {
        return ingredient.getCategory();
    }

    public boolean isExtra() {
        return extra;
    }
}