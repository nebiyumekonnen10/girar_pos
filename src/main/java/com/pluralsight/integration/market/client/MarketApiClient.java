package com.pluralsight.integration.market.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pluralsight.integration.market.config.MarketApiConfig;
import com.pluralsight.integration.market.exception.MarketApiException;
import com.pluralsight.integration.market.exception.MarketApiError;
import com.pluralsight.integration.market.model.OnlineOrder;
import com.pluralsight.integration.market.model.OnlineOrderStatus;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MarketApiClient {

    private final MarketApiConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private String token;

    public MarketApiClient(MarketApiConfig config) {

        this.config = Objects.requireNonNull(config);

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(config.connectTimeout())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(
                        SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
                );
    }

    public synchronized void login(
            String username,
            String password
    ) {

        logout();

        if (username == null || username.isBlank() ||
                password == null || password.isBlank()) {
            throw new MarketApiException(
                    "Username and password are required.",
                    MarketApiError.VALIDATION
            );
        }

        String requestBody = toJson(Map.of(
                "username", username.trim(),
                "password", password
        ));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(config.endpoint("/login"))
                .timeout(config.requestTimeout())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = send(request);

        if (response.statusCode() == 401) {
            throw new MarketApiException(
                    "Invalid username or password.", 401
            );
        }

        if (response.statusCode() != 200) {
            throw new MarketApiException(
                    "Unable to sign in to Girar Market.",
                    response.statusCode()
            );
        }

        JsonNode body;

        try {
            body = objectMapper.readTree(response.body());
        } catch (JsonProcessingException e) {
            throw new MarketApiException(
                    "Invalid authentication response.",
                    MarketApiError.INVALID_RESPONSE
            );
        }

        if (body == null) {
            throw new MarketApiException(
                    "Empty authentication response.",
                    MarketApiError.INVALID_RESPONSE
            );
        }

        String receivedToken = body.path("token").asText("");

        if (receivedToken.isBlank()) {
            receivedToken = response.headers()
                    .firstValue("Authorization")
                    .filter(value -> value.startsWith("Bearer "))
                    .map(value -> value.substring(7))
                    .orElse("");
        }

        if (receivedToken.isBlank() ||
                !receivedToken.matches(
                        "[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+"
                )) {
            throw new MarketApiException(
                    "Authentication token is missing or invalid.",
                    MarketApiError.INVALID_RESPONSE
            );
        }

        // Confirm administrator access before retaining the token.
        HttpRequest accessRequest = HttpRequest.newBuilder()
                .uri(config.endpoint("/pos/orders"))
                .timeout(config.requestTimeout())
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + receivedToken)
                .GET()
                .build();

        HttpResponse<String> accessResponse = send(accessRequest);

        if (accessResponse.statusCode() == 403) {
            throw new MarketApiException(
                    "Administrator access is required.", 403
            );
        }

        if (accessResponse.statusCode() != 200) {
            throw new MarketApiException(
                    "Unable to verify administrator access.",
                    accessResponse.statusCode()
            );
        }

        token = receivedToken;
    }

    public synchronized boolean isAuthenticated() {
        return token != null;
    }

    public synchronized void logout() {
        token = null;
    }

    public synchronized List<OnlineOrder> getOrders() {

        HttpRequest request = authenticatedRequest("/pos/orders")
                .GET()
                .build();

        HttpResponse<String> response = send(request);

        requireSuccess(response);

        try {
            List<OnlineOrder> orders = objectMapper.readValue(
                    response.body(),
                    new TypeReference<List<OnlineOrder>>() {}
            );

            if (orders == null ||
                    orders.stream().anyMatch(Objects::isNull)) {
                throw new MarketApiException(
                        "Invalid online order list.",
                    MarketApiError.INVALID_RESPONSE
                );
            }

            return List.copyOf(orders);

        } catch (JsonProcessingException e) {
            throw new MarketApiException(
                    "Unable to read online orders.",
                    MarketApiError.INVALID_RESPONSE
            );
        }
    }

    public synchronized OnlineOrder getOrder(int orderId) {

        if (orderId <= 0) {
            throw new MarketApiException(
                    "Order ID must be positive.",
                    MarketApiError.VALIDATION
            );
        }

        HttpRequest request = authenticatedRequest(
                "/pos/orders/" + orderId
        )
                .GET()
                .build();

        HttpResponse<String> response = send(request);

        requireSuccess(response);

        try {
            OnlineOrder order = objectMapper.readValue(
                    response.body(),
                    OnlineOrder.class
            );

            if (order == null || order.orderId() != orderId) {
                throw new MarketApiException(
                        "Invalid online order response.",
                    MarketApiError.INVALID_RESPONSE
                );
            }

            return order;

        } catch (JsonProcessingException e) {
            throw new MarketApiException(
                    "Unable to read online order.",
                    MarketApiError.INVALID_RESPONSE
            );
        }
    }

    public synchronized OnlineOrder updateOrderStatus(
            int orderId,
            OnlineOrderStatus status
    ) {

        if (orderId <= 0) {
            throw new MarketApiException(
                    "Order ID must be positive.",
                    MarketApiError.VALIDATION
            );
        }

        if (status == null) {
            throw new MarketApiException(
                    "Order status is required.",
                    MarketApiError.VALIDATION
            );
        }

        String requestBody = toJson(Map.of(
                "status", status.name()
        ));

        HttpRequest request = authenticatedRequest(
                "/pos/orders/" + orderId + "/status"
        )
                .header("Content-Type", "application/json")
                .method(
                        "PATCH",
                        HttpRequest.BodyPublishers.ofString(requestBody)
                )
                .build();

        HttpResponse<String> response;

        try {
            response = send(request);
            requireSuccess(response);

        } catch (MarketApiException e) {

            boolean uncertain = switch (e.getError()) {
                case CONNECTION, TIMEOUT, INTERRUPTED,
                     SERVER_ERROR, UNEXPECTED_RESPONSE -> true;
                default -> false;
            };

            if (uncertain) {
                throw new MarketApiException(
                        "Status update could not be confirmed. Refresh the order before retrying.",
                        e.getStatusCode(),
                        e.getError(),
                        true
                );
            }

            throw e;
        }

        try {
            OnlineOrder order = objectMapper.readValue(
                    response.body(),
                    OnlineOrder.class
            );

            if (order == null ||
                    order.orderId() != orderId ||
                    order.status() != status) {
                throw new MarketApiException(
                        "Invalid status update response. Refresh the order.",
                        200,
                        MarketApiError.INVALID_RESPONSE,
                        true
                );
            }

            return order;

        } catch (JsonProcessingException e) {
            throw new MarketApiException(
                    "Unable to read updated order. Refresh before retrying.",
                        200,
                        MarketApiError.INVALID_RESPONSE,
                        true
            );
        }
    }

    private HttpRequest.Builder authenticatedRequest(String path) {

        if (token == null) {
            throw new MarketApiException(
                    "Please sign in to Girar Market.", 401
            );
        }

        return HttpRequest.newBuilder()
                .uri(config.endpoint(path))
                .timeout(config.requestTimeout())
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + token);
    }

    private void requireSuccess(HttpResponse<String> response) {

        int status = response.statusCode();

        if (status == 200) {
            return;
        }

        if (status == 400) {
            throw new MarketApiException(
                    "Girar Market rejected the request.", 400
            );
        }

        if (status == 401) {
            logout();

            throw new MarketApiException(
                    "Session expired. Please sign in again.", 401
            );
        }

        if (status == 403) {
            logout();

            throw new MarketApiException(
                    "Administrator access is required.", 403
            );
        }

        if (status == 409) {
            throw new MarketApiException(
                    "Order status has changed or the transition is not allowed. Refresh the order.",
                    409
            );
        }

        if (status == 404) {
            throw new MarketApiException(
                    "Online order was not found.", 404
            );
        }

        throw new MarketApiException(
                "Girar Market could not complete the request.",
                status
        );
    }

    private String toJson(Object value) {

        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new MarketApiException(
                    "Unable to prepare API request.",
                    MarketApiError.REQUEST_ENCODING
            );
        }
    }

    private HttpResponse<String> send(HttpRequest request) {

        try {
            return httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
        } catch (HttpTimeoutException e) {
            throw new MarketApiException(
                    "Girar Market request timed out.",
                    MarketApiError.TIMEOUT
            );
        } catch (IOException e) {
            throw new MarketApiException(
                    "Unable to connect to Girar Market.",
                    MarketApiError.CONNECTION
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new MarketApiException(
                    "Girar Market request was interrupted.",
                    MarketApiError.INTERRUPTED
            );
        }
    }
}
