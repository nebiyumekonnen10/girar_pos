
package com.pluralsight.service;

import com.pluralsight.data.ReceiptFileManager;
import com.pluralsight.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    @TempDir
    Path tempDir;

    private final PricingService pricingService =
            new PricingService(PricingConfig.load());

    private final ReceiptFormatter formatter =
            new ReceiptFormatter(pricingService);

    @Test
    void checkoutSavesReceipt() throws IOException {

        ReceiptFileManager manager =
                new ReceiptFileManager(
                        tempDir.resolve("receipts").toString());

        OrderService service =
                new OrderService(formatter, manager);

        Order order = new Order();

        order.addItem(
                new Drink(DrinkFlavor.SPRITE, Size.MEDIUM), 2);

        order.addItem(
                new Side(SideType.SAMBUSA), 1);

        File receiptFile = service.checkout(order);

        assertTrue(receiptFile.exists());

        assertTrue(receiptFile.getName()
                .matches("\\d{8}-\\d{6}\\.txt"));

        String content = manager.readReceipt(receiptFile);

        assertTrue(content.contains("Total Items: 3"));
        assertTrue(content.contains("Order Total: $12.00"));

        assertEquals(1, manager.listReceipts().size());
    }

    @Test
    void emptyOrderCannotCheckout() throws IOException {

        ReceiptFileManager manager =
                new ReceiptFileManager(
                        tempDir.resolve("receipts").toString());

        OrderService service =
                new OrderService(formatter, manager);

        assertThrows(IllegalArgumentException.class, () ->
                service.checkout(new Order()));

        assertThrows(IllegalArgumentException.class, () ->
                service.checkout(null));

        assertTrue(manager.listReceipts().isEmpty());
    }

    @Test
    void failedCheckoutPreservesOrder() throws IOException {

        Path blockedFolder = tempDir.resolve("receipts");

        Files.writeString(blockedFolder, "Blocked folder");

        ReceiptFileManager manager =
                new ReceiptFileManager(blockedFolder.toString());

        OrderService service =
                new OrderService(formatter, manager);

        Order order = new Order();

        order.addItem(
                new Drink(DrinkFlavor.SPRITE, Size.MEDIUM), 2);

        assertThrows(IOException.class, () ->
                service.checkout(order));

        assertFalse(order.isEmpty());
        assertEquals(2, order.getTotalQuantity());

        assertEquals(new BigDecimal("8.00"),
                pricingService.calculateTotal(order));

        // Fix the folder and retry the same order
        Files.delete(blockedFolder);

        File savedReceipt = service.checkout(order);

        assertTrue(savedReceipt.exists());

        assertTrue(manager.readReceipt(savedReceipt)
                .contains("Order Total: $8.00"));
    }
}
