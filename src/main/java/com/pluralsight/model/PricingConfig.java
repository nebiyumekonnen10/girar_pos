package com.pluralsight.model;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Properties;

public final class PricingConfig {

    private final Properties prices;

    private PricingConfig(Properties prices) {
        this.prices = prices;
    }

    // Load the prices from the resources folder
    public static PricingConfig load() {

        Properties prices = new Properties();

        try (InputStream input = PricingConfig.class
                .getResourceAsStream("/girar_prices.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Pricing file not found");
            }

            prices.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to load prices", e);
        }

        PricingConfig config = new PricingConfig(prices);

        config.validatePrices();

        return config;
    }

    public BigDecimal getBasePrice(Size size) {
        return getPrice("BASE." + size.name());
    }

    public BigDecimal getMeatPrice(Size size) {
        return getPrice("MEAT." + size.name());
    }

    public BigDecimal getExtraMeatPrice(Size size) {
        return getPrice("EXTRA_MEAT." + size.name());
    }

    public BigDecimal getPremiumPrice(Size size) {
        return getPrice("PREMIUM." + size.name());
    }

    public BigDecimal getExtraPremiumPrice(Size size) {
        return getPrice("EXTRA_PREMIUM." + size.name());
    }

    public BigDecimal getDrinkPrice(Size size) {
        return getPrice("DRINK." + size.name());
    }

    public BigDecimal getSidePrice(SideType type) {
        return getPrice("SIDE." + type.name());
    }

    // Get the price and make sure it is valid
    private BigDecimal getPrice(String key) {

        String value = prices.getProperty(key);

        if (value == null) {
            throw new IllegalStateException(
                    "Missing price: " + key);
        }

        BigDecimal price;

        try {
            price = new BigDecimal(value.trim()).setScale(2, RoundingMode.UNNECESSARY);
        } catch (NumberFormatException | ArithmeticException e) {
            throw new IllegalStateException(
                    "Invalid price: " + key, e);
        }

        if (price.signum() < 0) {
            throw new IllegalStateException(
                    "Price cannot be negative: " + key);
        }

        return price;
    }

    // Check all prices when the file is loaded
    private void validatePrices() {

        for (Size size : Size.values()) {

            getBasePrice(size);
            getMeatPrice(size);
            getExtraMeatPrice(size);
            getPremiumPrice(size);
            getExtraPremiumPrice(size);
            getDrinkPrice(size);
        }

        for (SideType type : SideType.values()) {
            getSidePrice(type);
        }
    }
}
