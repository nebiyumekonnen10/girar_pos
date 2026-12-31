package com.pluralsight.integration.market.model;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public record OnlineOrderItem(
        int productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal,
        String customization
) {

    // Keep existing grocery orders and tests compatible.
    public OnlineOrderItem(
            int productId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {

        this(productId, productName, quantity,
                unitPrice, lineTotal, null);
    }

    public boolean hasCustomization() {
        return customization != null
                && !customization.isBlank();
    }

    public List<String> customizationParts() {

        if (!hasCustomization()) {
            return List.of();
        }

        return Arrays.stream(customization.split("\\|"))
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .toList();
    }

    public String displayName() {

        List<String> parts = customizationParts();

        return parts.isEmpty()
                ? productName
                : parts.get(0);
    }

    public List<String> preparationDetails() {

        List<String> parts = customizationParts();

        return parts.size() <= 1
                ? List.of()
                : List.copyOf(parts.subList(1, parts.size()));
    }
}
