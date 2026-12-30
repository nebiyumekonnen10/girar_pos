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

    public String formattedAddress() {
        return address + ", " + city + ", " + state + " " + zip;
    }
}
