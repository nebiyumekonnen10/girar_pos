package com.pluralsight.model;

public enum DrinkFlavor {

    COCA_COLA("Coca-Cola"),
    SPRITE("Sprite"),
    FANTA("Fanta");

    private final String displayName;

    DrinkFlavor(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}