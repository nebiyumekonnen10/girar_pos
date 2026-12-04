
package com.pluralsight.service;

import com.pluralsight.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PricingServiceTest {

    private final PricingConfig pricing = PricingConfig.load();

    private final PricingService service =
            new PricingService(pricing);

    @Test
    void basePlatterPrices() {

        assertEquals(new BigDecimal("14.00"),
                pricing.getBasePrice(Size.SMALL));

        assertEquals(new BigDecimal("19.00"),
                pricing.getBasePrice(Size.MEDIUM));

        assertEquals(new BigDecimal("29.00"),
                pricing.getBasePrice(Size.LARGE));
    }

    @Test
    void meatPrices() {

        assertEquals(new BigDecimal("4.00"),
                pricing.getMeatPrice(Size.SMALL));

        assertEquals(new BigDecimal("6.00"),
                pricing.getMeatPrice(Size.MEDIUM));

        assertEquals(new BigDecimal("9.00"),
                pricing.getMeatPrice(Size.LARGE));

        assertEquals(new BigDecimal("2.00"),
                pricing.getExtraMeatPrice(Size.SMALL));

        assertEquals(new BigDecimal("3.00"),
                pricing.getExtraMeatPrice(Size.MEDIUM));

        assertEquals(new BigDecimal("4.50"),
                pricing.getExtraMeatPrice(Size.LARGE));
    }

    @Test
    void premiumPrices() {

        assertEquals(new BigDecimal("1.50"),
                pricing.getPremiumPrice(Size.SMALL));

        assertEquals(new BigDecimal("2.50"),
                pricing.getPremiumPrice(Size.MEDIUM));

        assertEquals(new BigDecimal("4.00"),
                pricing.getPremiumPrice(Size.LARGE));

        assertEquals(new BigDecimal("0.75"),
                pricing.getExtraPremiumPrice(Size.SMALL));

        assertEquals(new BigDecimal("1.25"),
                pricing.getExtraPremiumPrice(Size.MEDIUM));

        assertEquals(new BigDecimal("2.00"),
                pricing.getExtraPremiumPrice(Size.LARGE));
    }

    @Test
    void platterWithExtraToppings() {

        Platter platter = new Platter(
                PlatterType.TIBS,
                Size.MEDIUM,
                List.of(
                        new Topping(Ingredient.BEEF_TIBS, true),
                        new Topping(Ingredient.AYIB, true)
                ),
                Preparation.REGULAR
        );

        assertEquals(new BigDecimal("31.75"),
                platter.calculatePrice(pricing));
    }

    @Test
    void freeToppingsDoNotIncreasePrice() {

        Platter platter = new Platter(
                PlatterType.VEGETARIAN,
                Size.MEDIUM,
                List.of(
                        new Topping(Ingredient.GOMEN, true),
                        new Topping(Ingredient.MISIR, false),
                        new Topping(Ingredient.AWAZE, false),
                        new Topping(Ingredient.INJERA, false)
                ),
                Preparation.REGULAR
        );

        assertEquals(new BigDecimal("19.00"),
                platter.calculatePrice(pricing));
    }

    @Test
    void drinkPrices() {

        for (DrinkFlavor flavor : DrinkFlavor.values()) {

            Drink small = new Drink(flavor, Size.SMALL);
            Drink medium = new Drink(flavor, Size.MEDIUM);
            Drink large = new Drink(flavor, Size.LARGE);

            assertEquals(new BigDecimal("3.00"),
                    small.calculatePrice(pricing));

            assertEquals(new BigDecimal("4.00"),
                    medium.calculatePrice(pricing));

            assertEquals(new BigDecimal("5.00"),
                    large.calculatePrice(pricing));
        }
    }

    @Test
    void sidePrices() {

        assertEquals(new BigDecimal("2.50"),
                new Side(SideType.EXTRA_INJERA)
                        .calculatePrice(pricing));

        assertEquals(new BigDecimal("4.00"),
                new Side(SideType.SAMBUSA)
                        .calculatePrice(pricing));

        assertEquals(new BigDecimal("4.50"),
                new Side(SideType.HOUSE_SALAD)
                        .calculatePrice(pricing));

        assertEquals(new BigDecimal("6.00"),
                new Side(SideType.SHIRO)
                        .calculatePrice(pricing));
    }

    @Test
    void calculateLineTotal() {

        Drink drink = new Drink(
                DrinkFlavor.SPRITE, Size.MEDIUM);

        OrderLine line = new OrderLine(drink, 3);

        assertEquals(new BigDecimal("12.00"),
                service.calculateLineTotal(line));
    }

    @Test
    void calculateMixedOrderTotal() {

        Order order = new Order();

        order.addItem(
                SignatureRecipe.SIGNATURE_TIBS.createPlatter(), 1);

        order.addItem(
                new Drink(DrinkFlavor.SPRITE, Size.MEDIUM), 2);

        order.addItem(
                new Side(SideType.SAMBUSA), 1);

        assertEquals(new BigDecimal("37.00"),
                service.calculateTotal(order));
    }

    @Test
    void emptyOrderTotal() {

        Order order = new Order();

        assertEquals(new BigDecimal("0.00"),
                service.calculateTotal(order));
    }

    @Test
    void rejectMissingPricing() {

        assertThrows(IllegalArgumentException.class, () ->
                new PricingService(null));
    }

    @Test
    void rejectMissingOrderOrLine() {

        assertThrows(IllegalArgumentException.class, () ->
                service.calculateTotal(null));

        assertThrows(IllegalArgumentException.class, () ->
                service.calculateLineTotal(null));
    }
}
