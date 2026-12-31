package com.pluralsight.integration.market.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OnlineOrderDetailsTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void readsRestaurantCustomizationFromApi() throws Exception {

        String json = """
                {
                    "productId": 88,
                    "productName": "Tibs",
                    "quantity": 1,
                    "unitPrice": 28.00,
                    "lineTotal": 28.00,
                    "customization": "Medium Tibs | Regular | Extra Beef Tibs | Gomen | Injera"
                }
                """;

        OnlineOrderItem item = mapper.readValue(
                json, OnlineOrderItem.class
        );

        assertTrue(item.hasCustomization());
        assertEquals("Medium Tibs", item.displayName());
        assertEquals(new BigDecimal("28.00"), item.unitPrice());

        assertEquals(
                List.of("Regular", "Extra Beef Tibs", "Gomen", "Injera"),
                item.preparationDetails()
        );
    }

    @Test
    void readsGroceryItemWithoutCustomization() throws Exception {

        String json = """
                {
                    "productId": 64,
                    "productName": "Berbere Spice",
                    "quantity": 1,
                    "unitPrice": 8.99,
                    "lineTotal": 8.99
                }
                """;

        OnlineOrderItem item = mapper.readValue(
                json, OnlineOrderItem.class
        );

        assertFalse(item.hasCustomization());
        assertEquals("Berbere Spice", item.displayName());
        assertTrue(item.preparationDetails().isEmpty());
    }

    @Test
    void supportsOriginalFiveArgumentConstructor() {

        OnlineOrderItem item = new OnlineOrderItem(
                64, "Berbere Spice", 1,
                new BigDecimal("8.99"),
                new BigDecimal("8.99")
        );

        assertNull(item.customization());
        assertFalse(item.hasCustomization());
        assertEquals("Berbere Spice", item.displayName());
    }

    @Test
    void displaysDrinkSizeWithoutExtraDetails() {

        OnlineOrderItem item = new OnlineOrderItem(
                92, "Coca-Cola", 1,
                new BigDecimal("5.00"),
                new BigDecimal("5.00"),
                "Large Coca-Cola"
        );

        assertTrue(item.hasCustomization());
        assertEquals("Large Coca-Cola", item.displayName());
        assertTrue(item.preparationDetails().isEmpty());
    }

    @Test
    void handlesBlankCustomization() {

        OnlineOrderItem item = new OnlineOrderItem(
                64, "Berbere Spice", 1,
                new BigDecimal("8.99"),
                new BigDecimal("8.99"),
                "   "
        );

        assertFalse(item.hasCustomization());
        assertEquals("Berbere Spice", item.displayName());
        assertTrue(item.customizationParts().isEmpty());
    }

    @Test
    void identifiesStorePickup() {

        OnlineOrder order = orderWithAddress("", "", "", "");

        assertTrue(order.isPickup());
        assertEquals("Store Pickup", order.formattedAddress());
    }

    @Test
    void supportsNullPickupAddressFields() {

        OnlineOrder order = orderWithAddress(
                null, null, null, null
        );

        assertTrue(order.isPickup());
        assertEquals("Store Pickup", order.formattedAddress());
    }

    @Test
    void preservesHistoricalDeliveryAddress() {

        OnlineOrder order = orderWithAddress(
                "123 Example Street", "Seattle", "WA", "98101"
        );

        assertFalse(order.isPickup());

        assertEquals(
                "123 Example Street, Seattle, WA 98101",
                order.formattedAddress()
        );
    }

    private OnlineOrder orderWithAddress(
            String address,
            String city,
            String state,
            String zip) {

        return new OnlineOrder(
                6,
                1,
                "Test Customer",
                LocalDateTime.of(2026, 12, 30, 12, 0),
                address,
                city,
                state,
                zip,
                new BigDecimal("64.99"),
                BigDecimal.ZERO,
                new BigDecimal("64.99"),
                List.of(),
                OnlineOrderStatus.NEW,
                LocalDateTime.of(2026, 12, 30, 12, 0),
                null
        );
    }
}
