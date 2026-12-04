
package com.pluralsight.service;

import com.pluralsight.model.Order;
import com.pluralsight.model.OrderLine;
import com.pluralsight.model.Receipt;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReceiptFormatter {

    private final PricingService pricingService;

    public ReceiptFormatter(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    public Receipt createReceipt(Order order,
                                 LocalDateTime placedAt) {

        if (order == null || order.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot create an empty receipt.");
        }

        BigDecimal total = pricingService.calculateTotal(order);

        StringBuilder content = new StringBuilder();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");

        content.append("================================\n");
        content.append("           GIRAR POS\n");
        content.append("          ORDER RECEIPT\n");
        content.append("================================\n");

        content.append("Date: ")
                .append(placedAt.format(formatter))
                .append("\n\n");

        // Add each item and its price
        for (OrderLine line : order.getLines()) {

            OrderLine singleItem =
                    new OrderLine(line.getItem(), 1);

            content.append(line.getItem().getDescription())
                    .append("\n");

            content.append("Quantity: ")
                    .append(line.getQuantity())
                    .append("\n");

            content.append("Unit Price: $")
                    .append(pricingService.calculateLineTotal(singleItem))
                    .append("\n");

            content.append("Subtotal: $")
                    .append(pricingService.calculateLineTotal(line))
                    .append("\n\n");
        }

        content.append("--------------------------------\n");

        content.append("Total Items: ")
                .append(order.getTotalQuantity())
                .append("\n");

        content.append("Order Total: $")
                .append(total)
                .append("\n");

        content.append("================================\n");
        content.append("Thank you for visiting Girar!\n");
        content.append("9911 Aurora Ave N\n");
        content.append("Seattle, WA 98103\n");
        content.append("(206) 702-0655\n");
        content.append("www.girars.com\n");

        return new Receipt(
                placedAt, total, content.toString());
    }
}
