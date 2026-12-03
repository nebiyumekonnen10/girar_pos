package com.pluralsight.model;

public enum Ingredient {

    // Meat
    BEEF_TIBS("Beef Tibs", ToppingCategory.MEAT, false),
    LAMB_TIBS("Lamb Tibs", ToppingCategory.MEAT, false),
    KITFO("Kitfo", ToppingCategory.MEAT, false),
    DORO_WAT("Doro Wat", ToppingCategory.MEAT, false),
    SEGA_WAT("Sega Wat", ToppingCategory.MEAT, false),
    ALICHA_WAT("Alicha Wat", ToppingCategory.MEAT, false),

    // Premium toppings
    AYIB("Ayib", ToppingCategory.PREMIUM, false),
    SPICED_AYIB("Spiced Ayib", ToppingCategory.PREMIUM, false),
    NITER_KIBBEH("Niter Kibbeh", ToppingCategory.PREMIUM, false),
    BOILED_EGG("Boiled Egg", ToppingCategory.PREMIUM, false),

    // Regular toppings
    MISIR("Misir", ToppingCategory.REGULAR, true),
    KIK_ALICHA("Kik Alicha", ToppingCategory.REGULAR, true),
    GOMEN("Gomen", ToppingCategory.REGULAR, true),
    TIKIL_GOMEN("Tikil Gomen", ToppingCategory.REGULAR, true),
    SHIRO("Shiro", ToppingCategory.REGULAR, true),
    POTATOES("Potatoes", ToppingCategory.REGULAR, true),
    TOMATO_SALAD("Tomato Salad", ToppingCategory.REGULAR, true),
    BEETROOT("Beetroot", ToppingCategory.REGULAR, true),
    HOUSE_SALAD("House Salad", ToppingCategory.REGULAR, true),

    // Condiments
    AWAZE("Awaze", ToppingCategory.CONDIMENT, true),
    MITMITA("Mitmita", ToppingCategory.CONDIMENT, true),
    BERBERE("Berbere", ToppingCategory.CONDIMENT, true),
    GREEN_CHILI("Green Chili", ToppingCategory.CONDIMENT, true),
    SENAFICH("Senafich", ToppingCategory.CONDIMENT, true),
    HOUSE_SAUCE("House Sauce", ToppingCategory.CONDIMENT, true),

    // Sides that come with the platter
    INJERA("Injera", ToppingCategory.INCLUDED_SIDE, true),
    DABO("Dabo", ToppingCategory.INCLUDED_SIDE, true);

    private final String displayName;
    private final ToppingCategory category;
    private final boolean fastingFriendly;

    Ingredient(String displayName, ToppingCategory category,
               boolean fastingFriendly) {
        this.displayName = displayName;
        this.category = category;
        this.fastingFriendly = fastingFriendly;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ToppingCategory getCategory() {
        return category;
    }

    // Check if the ingredient can be added to a fasting platter
    public boolean isFastingFriendly() {
        return fastingFriendly;
    }
}