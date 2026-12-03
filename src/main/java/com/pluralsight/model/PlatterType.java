package com.pluralsight.model;

public enum PlatterType {
    TIBS("Tibs"),
    VEGETARIAN("Vegetarian"),
    MEAT_COMBO("Meat Combo"),
    GIRAR_COMBO("Girar Combo");

    private final String displayName;

    PlatterType(String displayName) {
        this.displayName = displayName;
    }

    // Get the platter name for the menu
    public String getDisplayName() {
        return displayName;
    }
}