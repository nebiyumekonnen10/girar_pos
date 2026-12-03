package com.pluralsight.model;

import java.math.BigDecimal;

public final class Side extends MenuItem {

    private final SideType type;

    public Side(SideType type) {

        super(getSideName(type));

        this.type = type;
    }

    private static String getSideName(SideType type) {

        // Make sure a side was selected
        if (type == null) {
            throw new IllegalArgumentException("Select a side");
        }

        return type.getDisplayName();
    }

    public SideType getType() {
        return type;
    }

    // Get the price of the selected side
    @Override
    public BigDecimal calculatePrice(PricingConfig pricing) {

        if (pricing == null) {
            throw new IllegalArgumentException("Pricing is required");
        }

        return pricing.getSidePrice(type);
    }

    @Override
    public String getDescription() {
        return getName();
    }
}