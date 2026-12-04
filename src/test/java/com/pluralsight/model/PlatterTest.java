
package com.pluralsight.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlatterTest {

    @Test
    void createPlatter() {

        List<Topping> toppings = List.of(
                new Topping(Ingredient.BEEF_TIBS, false),
                new Topping(Ingredient.GOMEN, false),
                new Topping(Ingredient.INJERA, false)
        );

        Platter platter = new Platter(
                PlatterType.TIBS,
                Size.MEDIUM,
                toppings,
                Preparation.REGULAR
        );

        assertEquals(PlatterType.TIBS, platter.getType());
        assertEquals(Size.MEDIUM, platter.getSize());
        assertEquals(Preparation.REGULAR, platter.getPreparation());
        assertEquals(3, platter.getToppings().size());
    }

    @Test
    void platterDescription() {

        Platter platter = new Platter(
                PlatterType.TIBS,
                Size.LARGE,
                List.of(
                        new Topping(Ingredient.BEEF_TIBS, true)
                ),
                Preparation.EXTRA_SPICY
        );

        assertEquals(
                "Large Tibs | Extra Spicy | Extra Beef Tibs",
                platter.getDescription()
        );
    }

    @Test
    void rejectDuplicateIngredients() {

        List<Topping> toppings = List.of(
                new Topping(Ingredient.BEEF_TIBS, false),
                new Topping(Ingredient.BEEF_TIBS, true)
        );

        assertThrows(IllegalArgumentException.class, () ->
                new Platter(
                        PlatterType.TIBS,
                        Size.MEDIUM,
                        toppings,
                        Preparation.REGULAR
                )
        );
    }

    @Test
    void rejectMeatOnVegetarianPlatter() {

        assertThrows(IllegalArgumentException.class, () ->
                new Platter(
                        PlatterType.VEGETARIAN,
                        Size.MEDIUM,
                        List.of(new Topping(
                                Ingredient.BEEF_TIBS, false)),
                        Preparation.REGULAR
                )
        );
    }

    @Test
    void rejectPremiumDairyOnVegetarianPlatter() {

        assertThrows(IllegalArgumentException.class, () ->
                new Platter(
                        PlatterType.VEGETARIAN,
                        Size.MEDIUM,
                        List.of(new Topping(
                                Ingredient.AYIB, false)),
                        Preparation.REGULAR
                )
        );
    }

    @Test
    void createVegetarianPlatter() {

        Platter platter = new Platter(
                PlatterType.VEGETARIAN,
                Size.MEDIUM,
                List.of(
                        new Topping(Ingredient.MISIR, false),
                        new Topping(Ingredient.GOMEN, false),
                        new Topping(Ingredient.INJERA, false)
                ),
                Preparation.REGULAR
        );

        assertEquals(3, platter.getToppings().size());

        for (Topping topping : platter.getToppings()) {

            assertTrue(
                    topping.getIngredient().isFastingFriendly()
            );
        }
    }

    @Test
    void rejectMissingSize() {

        assertThrows(IllegalArgumentException.class, () ->
                new Platter(
                        PlatterType.TIBS,
                        null,
                        List.of(),
                        Preparation.REGULAR
                )
        );
    }

    @Test
    void rejectMissingPreparation() {

        assertThrows(IllegalArgumentException.class, () ->
                new Platter(
                        PlatterType.TIBS,
                        Size.MEDIUM,
                        List.of(),
                        null
                )
        );
    }

    @Test
    void originalIngredientsRemainUnchanged() {

        List<Topping> toppings = new ArrayList<>();

        toppings.add(
                new Topping(Ingredient.BEEF_TIBS, false)
        );

        Platter platter = new Platter(
                PlatterType.TIBS,
                Size.MEDIUM,
                toppings,
                Preparation.REGULAR
        );

        toppings.clear();

        assertEquals(1, platter.getToppings().size());
    }
}
