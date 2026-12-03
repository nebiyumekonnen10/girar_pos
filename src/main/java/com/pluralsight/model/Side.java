package com.pluralsight.model;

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

    @Override
    public String getDescription() {
        return getName();
    }
}