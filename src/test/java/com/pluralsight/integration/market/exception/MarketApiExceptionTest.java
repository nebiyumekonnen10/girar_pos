package com.pluralsight.integration.market.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MarketApiExceptionTest {

    @Test
    void classifiesAuthenticationErrors() {

        MarketApiException unauthorized =
                new MarketApiException("Unauthorized", 401);

        MarketApiException forbidden =
                new MarketApiException("Forbidden", 403);

        assertEquals(
                MarketApiError.AUTHENTICATION,
                unauthorized.getError()
        );

        assertEquals(
                MarketApiError.ACCESS_DENIED,
                forbidden.getError()
        );

        assertTrue(unauthorized.requiresAuthentication());
        assertTrue(forbidden.requiresAuthentication());
    }

    @Test
    void conflictRequiresRefresh() {

        MarketApiException exception =
                new MarketApiException("Conflict", 409);

        assertEquals(MarketApiError.CONFLICT, exception.getError());
        assertEquals(409, exception.getStatusCode());
        assertTrue(exception.isRefreshRequired());
    }

    @Test
    void classifiesServerErrors() {

        MarketApiException exception =
                new MarketApiException("Server error", 503);

        assertEquals(
                MarketApiError.SERVER_ERROR,
                exception.getError()
        );

        assertFalse(exception.requiresAuthentication());
    }

    @Test
    void uncertainTimeoutRequiresRefresh() {

        MarketApiException exception =
                new MarketApiException(
                        "Update could not be confirmed",
                        0,
                        MarketApiError.TIMEOUT,
                        true
                );

        assertEquals(MarketApiError.TIMEOUT, exception.getError());
        assertTrue(exception.isRefreshRequired());
        assertFalse(exception.requiresAuthentication());
    }
}
