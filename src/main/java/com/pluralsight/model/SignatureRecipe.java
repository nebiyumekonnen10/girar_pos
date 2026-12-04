
package com.pluralsight.model;

import java.util.ArrayList;
import java.util.List;

public enum SignatureRecipe {

    SIGNATURE_TIBS(
            "Signature Tibs",
            PlatterType.TIBS,
            Size.MEDIUM,
            List.of(
                    Ingredient.BEEF_TIBS,
                    Ingredient.GOMEN,
                    Ingredient.HOUSE_SALAD,
                    Ingredient.AWAZE,
                    Ingredient.INJERA
            )
    ),

    SIGNATURE_VEGETARIAN(
            "Signature Vegetarian",
            PlatterType.VEGETARIAN,
            Size.MEDIUM,
            List.of(
                    Ingredient.MISIR,
                    Ingredient.KIK_ALICHA,
                    Ingredient.GOMEN,
                    Ingredient.TIKIL_GOMEN,
                    Ingredient.SHIRO,
                    Ingredient.INJERA
            )
    ),

    SIGNATURE_MEAT_COMBO(
            "Signature Meat Combo",
            PlatterType.MEAT_COMBO,
            Size.MEDIUM,
            List.of(
                    Ingredient.SEGA_WAT,
                    Ingredient.ALICHA_WAT,
                    Ingredient.HOUSE_SALAD,
                    Ingredient.AWAZE,
                    Ingredient.INJERA
            )
    ),

    GIRAR_SPECIAL(
            "Girar Special",
            PlatterType.GIRAR_COMBO,
            Size.LARGE,
            List.of(
                    Ingredient.BEEF_TIBS,
                    Ingredient.LAMB_TIBS,
                    Ingredient.DORO_WAT,
                    Ingredient.SEGA_WAT,
                    Ingredient.HOUSE_SALAD,
                    Ingredient.AWAZE,
                    Ingredient.INJERA
            )
    );

    private final String displayName;
    private final PlatterType type;
    private final Size size;
    private final List<Ingredient> ingredients;

    SignatureRecipe(String displayName,
                    PlatterType type,
                    Size size,
                    List<Ingredient> ingredients) {

        this.displayName = displayName;
        this.type = type;
        this.size = size;
        this.ingredients = ingredients;
    }

    public String getDisplayName() {
        return displayName;
    }

    // Create a new platter from the signature recipe
    public Platter createPlatter() {

        List<Topping> toppings = new ArrayList<>();

        for (Ingredient ingredient : ingredients) {

            toppings.add(new Topping(ingredient, false));
        }

        return new Platter(
                type, size, toppings, Preparation.REGULAR);
    }
}
