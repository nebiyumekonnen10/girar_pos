package com.pluralsight.service;

import com.pluralsight.data.ReceiptFileManager;
import com.pluralsight.model.Order;
import com.pluralsight.model.Receipt;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;

public class OrderService {

    private final ReceiptFormatter receiptFormatter;
    private final ReceiptFileManager receiptFileManager;

    public OrderService(ReceiptFormatter receiptFormatter,
                        ReceiptFileManager receiptFileManager) {

        this.receiptFormatter = receiptFormatter;
        this.receiptFileManager = receiptFileManager;
    }

    // Create and save the completed order receipt
    public File checkout(Order order) throws IOException {

        if (order == null || order.isEmpty()) {

            throw new IllegalArgumentException(
                    "Cannot checkout an empty order.");
        }

        LocalDateTime placedAt = LocalDateTime.now();

        Receipt receipt = receiptFormatter.createReceipt(
                order, placedAt);

        return receiptFileManager.save(receipt);
    }
}