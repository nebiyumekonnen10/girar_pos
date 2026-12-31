package com.pluralsight.integration.market.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record OnlineOrder(
        int orderId,
        int customerId,
        String customerName,
        LocalDateTime date,
        String address,
        String city,
        String state,
        String zip,
        BigDecimal subtotal,
        BigDecimal shippingAmount,
        BigDecimal total,
        List<OnlineOrderItem> items,
        OnlineOrderStatus status,
        LocalDateTime statusUpdatedAt,
        Integer statusUpdatedBy
) {

    public OnlineOrder {
        Objects.requireNonNull(status, "Order status is required");
        items = List.copyOf(items);
    }

    public boolean isCompleted() {
        return status.isCompleted();
    }

    public int totalQuantity() {
        return items.stream()
                .mapToInt(OnlineOrderItem::quantity)
                .sum();
    }

    // Pickup orders do not have a delivery address.
    public boolean isPickup() {
        return blank(address)
                && blank(city)
                && blank(state)
                && blank(zip);
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public String formattedAddress() {

        if (isPickup()) {
            return "Store Pickup";
        }

        return safe(address) + ", "
                + safe(city) + ", "
                + safe(state) + " "
                + safe(zip);
    }
}
