package com.pluralsight.model;

public enum Size {
    SMALL("Small"),
    MEDIUM("Medium"),
    LARGE("Large");

    private final String displayName;

    Size(String displayName) {
        this.displayName = displayName;
    }

    // Get the size name to display on the menu
    public String getDisplayName() {
        return displayName;
    }
}