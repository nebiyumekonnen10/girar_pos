package com.pluralsight.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Receipt {

    private final LocalDateTime placedAt;
    private final BigDecimal total;
    private final String content;

    public Receipt(LocalDateTime placedAt,
                   BigDecimal total,
                   String content) {

        this.placedAt = placedAt;
        this.total = total;
        this.content = content;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getContent() {
        return content;
    }

    // Create the receipt filename from the order date
    public String getFilename() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

        return placedAt.format(formatter) + ".txt";
    }
}