package com.pluralsight.service;

import com.pluralsight.model.Order;
import com.pluralsight.model.OrderLine;
import com.pluralsight.model.PricingConfig;

import java.math.BigDecimal;

public class PricingService {

    private final PricingConfig pricing;

    public PricingService(PricingConfig pricing) {

        if (pricing == null) {
            throw new IllegalArgumentException("Pricing is required");
        }

        this.pricing = pricing;
    }

    // Calculate the price of an item with its quantity
    public BigDecimal calculateLineTotal(OrderLine line) {

        if (line == null) {
            throw new IllegalArgumentException("Order line is required");
        }

        BigDecimal unitPrice = line.getItem().calculatePrice(pricing);

        return unitPrice.multiply(
                BigDecimal.valueOf(line.getQuantity()));
    }

    // Add all the line totals
    public BigDecimal calculateTotal(Order order) {

        if (order == null) {
            throw new IllegalArgumentException("Order is required");
        }

        BigDecimal total = new BigDecimal("0.00");

        for (OrderLine line : order.getLines()) {
            total = total.add(calculateLineTotal(line));
        }

        return total;
    }
}