package com.pluralsight.model;

import java.math.BigDecimal;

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

    // Each item will calculate its own price
    public abstract BigDecimal calculatePrice(PricingConfig pricing);
}