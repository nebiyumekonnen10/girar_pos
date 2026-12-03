package com.pluralsight.model;

public enum SideType {

    EXTRA_INJERA("Extra Injera"),
    SAMBUSA("Sambusa"),
    HOUSE_SALAD("House Salad"),
    SHIRO("Shiro");

    private final String displayName;

    SideType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}