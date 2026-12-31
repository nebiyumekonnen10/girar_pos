package com.pluralsight.integration.market.config;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class MarketApiConfigTest {

    private MarketApiConfig config(String url) {
        return new MarketApiConfig(
                URI.create(url),
                Duration.ofSeconds(5),
                Duration.ofSeconds(10)
        );
    }

    @Test
    void acceptsLocalHttp() {
        assertEquals(
                URI.create("http://127.0.0.1:8080"),
                config("http://127.0.0.1:8080").baseUri()
        );
    }

    @Test
    void acceptsRemoteHttps() {
        assertEquals(
                URI.create("https://example.com"),
                config("https://example.com").baseUri()
        );
    }

    @Test
    void rejectsRemotePlaintextHttp() {
        assertThrows(
                IllegalArgumentException.class,
                () -> config("http://example.com")
        );
    }

    @Test
    void rejectsInvalidScheme() {
        assertThrows(
                IllegalArgumentException.class,
                () -> config("ftp://example.com")
        );
    }

    @Test
    void rejectsNonPositiveTimeout() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new MarketApiConfig(
                        URI.create("http://127.0.0.1:8080"),
                        Duration.ZERO,
                        Duration.ofSeconds(10)
                )
        );
    }

    @Test
    void buildsEndpointAndRejectsExternalPath() {

        MarketApiConfig config =
                config("http://127.0.0.1:8080/");

        assertEquals(
                URI.create("http://127.0.0.1:8080/pos/orders"),
                config.endpoint("/pos/orders")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> config.endpoint("//example.com")
        );
    }
}
