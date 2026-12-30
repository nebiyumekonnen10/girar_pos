package com.pluralsight.integration.market.config;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;

public record MarketApiConfig(
        URI baseUri,
        Duration connectTimeout,
        Duration requestTimeout
) {

    public static final String DEFAULT_API_URL =
            "http://127.0.0.1:8080";

    public static final String API_URL_ENV =
            "GIRAR_MARKET_API_URL";

    public MarketApiConfig {

        Objects.requireNonNull(baseUri, "API URL is required");
        Objects.requireNonNull(connectTimeout);
        Objects.requireNonNull(requestTimeout);

        String scheme = baseUri.getScheme();
        String host = baseUri.getHost();

        if (host == null ||
                (!"http".equalsIgnoreCase(scheme) &&
                 !"https".equalsIgnoreCase(scheme))) {
            throw new IllegalArgumentException(
                    "API URL must use HTTP or HTTPS"
            );
        }

        if (baseUri.getUserInfo() != null ||
                baseUri.getQuery() != null ||
                baseUri.getFragment() != null) {
            throw new IllegalArgumentException(
                    "Invalid API base URL"
            );
        }

        String path = baseUri.getPath();

        if (path != null &&
                !path.isEmpty() &&
                !path.equals("/")) {
            throw new IllegalArgumentException(
                    "API URL must not contain a path"
            );
        }

        boolean localHost =
                "localhost".equalsIgnoreCase(host) ||
                "127.0.0.1".equals(host) ||
                "[::1]".equals(host);

        if ("http".equalsIgnoreCase(scheme) && !localHost) {
            throw new IllegalArgumentException(
                    "Remote API connections require HTTPS"
            );
        }

        if (connectTimeout.isZero() ||
                connectTimeout.isNegative() ||
                requestTimeout.isZero() ||
                requestTimeout.isNegative()) {
            throw new IllegalArgumentException(
                    "Timeouts must be positive"
            );
        }

        String normalized = baseUri.toString();

        if (normalized.endsWith("/")) {
            normalized = normalized.substring(
                    0, normalized.length() - 1
            );
        }

        baseUri = URI.create(normalized);
    }

    public static MarketApiConfig load() {

        String configuredUrl = System.getenv(API_URL_ENV);

        if (configuredUrl == null || configuredUrl.isBlank()) {
            configuredUrl = DEFAULT_API_URL;
        }

        return new MarketApiConfig(
                URI.create(configuredUrl.trim()),
                Duration.ofSeconds(5),
                Duration.ofSeconds(10)
        );
    }

    public URI endpoint(String path) {

        if (path == null ||
                !path.startsWith("/") ||
                path.startsWith("//")) {
            throw new IllegalArgumentException(
                    "Invalid API endpoint path"
            );
        }

        URI endpoint = URI.create(baseUri.toString() + path);

        if (endpoint.getFragment() != null) {
            throw new IllegalArgumentException(
                    "Endpoint must not contain a fragment"
            );
        }

        return endpoint;
    }
}
