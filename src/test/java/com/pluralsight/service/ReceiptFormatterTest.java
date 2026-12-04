
package com.pluralsight.service;

import com.pluralsight.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReceiptFormatterTest {

    private final PricingService pricingService =
            new PricingService(PricingConfig.load());

    private final ReceiptFormatter formatter =
            new ReceiptFormatter(pricingService);

    private final LocalDateTime date =
            LocalDateTime.of(2026, 12, 3, 10, 30, 0);

    @Test
    void receiptFilename() {

        Order order = new Order();

        order.addItem(new Side(SideType.SAMBUSA), 1);

        Receipt receipt = formatter.createReceipt(order, date);

        assertEquals("20261203-103000.txt",
                receipt.getFilename());

        assertEquals(date, receipt.getPlacedAt());
    }

    @Test
    void receiptContainsOrderDetails() {

        Order order = new Order();

        order.addItem(
                SignatureRecipe.SIGNATURE_TIBS.createPlatter(), 1);

        order.addItem(
                new Drink(DrinkFlavor.SPRITE, Size.MEDIUM), 2);

        order.addItem(
                new Side(SideType.SAMBUSA), 1);

        Receipt receipt = formatter.createReceipt(order, date);

        String content = receipt.getContent();

        assertEquals(new BigDecimal("37.00"),
                receipt.getTotal());

        assertTrue(content.contains("GIRAR POS"));
        assertTrue(content.contains("ORDER RECEIPT"));
        assertTrue(content.contains("Date: 12/03/2026 10:30:00"));

        assertTrue(content.contains("Medium Tibs | Regular"));
        assertTrue(content.contains("Beef Tibs"));
        assertTrue(content.contains("Subtotal: $25.00"));

        assertTrue(content.contains(
                "Medium Sprite\n" +
                        "Quantity: 2\n" +
                        "Unit Price: $4.00\n" +
                        "Subtotal: $8.00"));

        assertTrue(content.contains("Sambusa"));
        assertTrue(content.contains("Total Items: 4"));
        assertTrue(content.contains("Order Total: $37.00"));

        assertTrue(content.contains("9911 Aurora Ave N"));
        assertTrue(content.contains("Seattle, WA 98103"));
        assertTrue(content.contains("(206) 702-0655"));
        assertTrue(content.contains("www.girars.com"));
    }

    @Test
    void receiptDoesNotChangeWhenOrderChanges() {

        Order order = new Order();

        order.addItem(new Side(SideType.SAMBUSA), 1);

        Receipt receipt = formatter.createReceipt(order, date);

        order.changeQuantity(0, 3);

        assertEquals(new BigDecimal("4.00"),
                receipt.getTotal());

        assertTrue(receipt.getContent()
                .contains("Order Total: $4.00"));

        assertEquals(new BigDecimal("12.00"),
                pricingService.calculateTotal(order));
    }

    @Test
    void rejectEmptyReceipt() {

        assertThrows(IllegalArgumentException.class, () ->
                formatter.createReceipt(new Order(), date));

        assertThrows(IllegalArgumentException.class, () ->
                formatter.createReceipt(null, date));
    }
}
