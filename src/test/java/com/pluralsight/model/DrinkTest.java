
package com.pluralsight.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DrinkTest {

    @Test
    void createDrink() {

        Drink drink = new Drink(
                DrinkFlavor.SPRITE,
                Size.MEDIUM
        );

        assertEquals(DrinkFlavor.SPRITE, drink.getFlavor());
        assertEquals(Size.MEDIUM, drink.getSize());
        assertEquals("Sprite", drink.getName());
    }

    @Test
    void drinkDescription() {

        Drink drink = new Drink(
                DrinkFlavor.FANTA,
                Size.LARGE
        );

        assertEquals(
                "Large Fanta",
                drink.getDescription()
        );
    }

    @Test
    void rejectMissingFlavor() {

        assertThrows(IllegalArgumentException.class, () ->
                new Drink(null, Size.MEDIUM)
        );
    }

    @Test
    void rejectMissingSize() {

        assertThrows(IllegalArgumentException.class, () ->
                new Drink(DrinkFlavor.SPRITE, null)
        );
    }
}
