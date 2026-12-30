package com.pluralsight.integration.market.exception;

import java.util.Objects;

public class MarketApiException extends RuntimeException {

    private final int statusCode;
    private final MarketApiError error;
    private final boolean refreshRequired;

    public MarketApiException(String message) {
        this(message, 0);
    }

    public MarketApiException(String message, int statusCode) {
        this(message, statusCode, classify(statusCode),
                statusCode == 409);
    }

    public MarketApiException(
            String message,
            MarketApiError error
    ) {
        this(message, 0, error, false);
    }

    public MarketApiException(
            String message,
            int statusCode,
            MarketApiError error,
            boolean refreshRequired
    ) {
        super(message);
        this.statusCode = statusCode;
        this.error = Objects.requireNonNull(error);
        this.refreshRequired = refreshRequired;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public MarketApiError getError() {
        return error;
    }

    public boolean isRefreshRequired() {
        return refreshRequired;
    }

    public boolean requiresAuthentication() {
        return error == MarketApiError.AUTHENTICATION ||
                error == MarketApiError.ACCESS_DENIED;
    }

    private static MarketApiError classify(int statusCode) {

        return switch (statusCode) {
            case 400 -> MarketApiError.VALIDATION;
            case 401 -> MarketApiError.AUTHENTICATION;
            case 403 -> MarketApiError.ACCESS_DENIED;
            case 404 -> MarketApiError.NOT_FOUND;
            case 409 -> MarketApiError.CONFLICT;
            default -> {
                if (statusCode >= 500 && statusCode <= 599) {
                    yield MarketApiError.SERVER_ERROR;
                }

                if (statusCode != 0) {
                    yield MarketApiError.UNEXPECTED_RESPONSE;
                }

                yield MarketApiError.UNKNOWN;
            }
        };
    }
}
