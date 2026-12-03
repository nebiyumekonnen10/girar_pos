package com.pluralsight.model;

public final class Drink extends MenuItem {

    private final DrinkFlavor flavor;
    private final Size size;

    public Drink(DrinkFlavor flavor, Size size) {

        super(getDrinkName(flavor));

        // Make sure a drink size was selected
        if (size == null) {
            throw new IllegalArgumentException("Select a drink size");
        }

        this.flavor = flavor;
        this.size = size;
    }

    private static String getDrinkName(DrinkFlavor flavor) {

        // Make sure a drink was selected
        if (flavor == null) {
            throw new IllegalArgumentException("Select a drink");
        }

        return flavor.getDisplayName();
    }

    public DrinkFlavor getFlavor() {
        return flavor;
    }

    public Size getSize() {
        return size;
    }

    @Override
    public String getDescription() {
        return size.getDisplayName() + " " + getName();
    }
}