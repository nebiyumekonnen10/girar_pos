
package com.pluralsight.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ToppingTest {

    @Test
    void createRegularTopping() {

        Topping topping = new Topping(
                Ingredient.BEEF_TIBS, false
        );

        assertEquals(
                Ingredient.BEEF_TIBS,
                topping.getIngredient()
        );

        assertFalse(topping.isExtra());
    }

    @Test
    void createExtraTopping() {

        Topping topping = new Topping(
                Ingredient.BEEF_TIBS, true
        );

        assertTrue(topping.isExtra());
    }

    @Test
    void checkToppingCategory() {

        Topping topping = new Topping(
                Ingredient.BEEF_TIBS, false
        );

        assertEquals(
                ToppingCategory.MEAT,
                topping.getCategory()
        );
    }

    @Test
    void rejectMissingIngredient() {

        assertThrows(IllegalArgumentException.class, () ->
                new Topping(null, false)
        );
    }

    @Test
    void rejectExtraCondiment() {

        assertThrows(IllegalArgumentException.class, () ->
                new Topping(Ingredient.AWAZE, true)
        );
    }

    @Test
    void rejectExtraIncludedSide() {

        assertThrows(IllegalArgumentException.class, () ->
                new Topping(Ingredient.INJERA, true)
        );
    }
}
