package com.pluralsight.model;

public enum ToppingCategory {
    MEAT("Meat"),
    PREMIUM("Premium Toppings"),
    REGULAR("Regular Toppings"),
    CONDIMENT("Condiments"),
    INCLUDED_SIDE("Included Sides");

    private final String displayName;

    ToppingCategory(String displayName) {
        this.displayName = displayName;
    }

    // Get the category name for the menu
    public String getDisplayName() {
        return displayName;
    }
}