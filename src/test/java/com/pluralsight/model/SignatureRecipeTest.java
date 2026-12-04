
package com.pluralsight.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SignatureRecipeTest {

    private final PricingConfig pricing = PricingConfig.load();

    @Test
    void signatureTibsPrice() {

        Platter platter =
                SignatureRecipe.SIGNATURE_TIBS.createPlatter();

        assertEquals(Size.MEDIUM, platter.getSize());

        assertEquals(new BigDecimal("25.00"),
                platter.calculatePrice(pricing));
    }

    @Test
    void signatureVegetarianPrice() {

        Platter platter =
                SignatureRecipe.SIGNATURE_VEGETARIAN.createPlatter();

        assertEquals(PlatterType.VEGETARIAN, platter.getType());

        assertEquals(new BigDecimal("19.00"),
                platter.calculatePrice(pricing));
    }

    @Test
    void signatureMeatComboPrice() {

        Platter platter =
                SignatureRecipe.SIGNATURE_MEAT_COMBO.createPlatter();

        assertEquals(new BigDecimal("31.00"),
                platter.calculatePrice(pricing));
    }

    @Test
    void girarSpecialPrice() {

        Platter platter =
                SignatureRecipe.GIRAR_SPECIAL.createPlatter();

        assertEquals(Size.LARGE, platter.getSize());

        assertEquals(new BigDecimal("65.00"),
                platter.calculatePrice(pricing));
    }

    @Test
    void vegetarianRecipeIsFastingFriendly() {

        Platter platter =
                SignatureRecipe.SIGNATURE_VEGETARIAN.createPlatter();

        for (Topping topping : platter.getToppings()) {

            assertTrue(
                    topping.getIngredient().isFastingFriendly());
        }
    }

    @Test
    void customizationDoesNotChangeOriginalRecipe() {

        Platter original =
                SignatureRecipe.SIGNATURE_TIBS.createPlatter();

        List<Topping> toppings =
                new ArrayList<>(original.getToppings());

        toppings.set(0,
                new Topping(Ingredient.BEEF_TIBS, true));

        toppings.add(
                new Topping(Ingredient.AYIB, false));

        Platter customized = new Platter(
                original.getType(),
                Size.LARGE,
                toppings,
                Preparation.EXTRA_SPICY
        );

        Platter newOriginal =
                SignatureRecipe.SIGNATURE_TIBS.createPlatter();

        assertEquals(new BigDecimal("46.50"),
                customized.calculatePrice(pricing));

        assertEquals(new BigDecimal("25.00"),
                original.calculatePrice(pricing));

        assertEquals(new BigDecimal("25.00"),
                newOriginal.calculatePrice(pricing));

        assertEquals(original.getDescription(),
                newOriginal.getDescription());

        assertNotSame(original, newOriginal);
    }
}
