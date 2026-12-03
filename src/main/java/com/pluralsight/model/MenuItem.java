package com.pluralsight.model;

public abstract class MenuItem {

    private final String name;

    public MenuItem(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // Each item will have its own description
    public abstract String getDescription();
}