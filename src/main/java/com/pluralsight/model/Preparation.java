package com.pluralsight.model;

public enum Preparation {

    MILD("Mild"),
    REGULAR("Regular"),
    EXTRA_SPICY("Extra Spicy");

    private final String displayName;

    Preparation(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}