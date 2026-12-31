package com.pluralsight.integration.market.client;

import com.pluralsight.integration.market.config.MarketApiConfig;
import com.pluralsight.integration.market.exception.MarketApiError;
import com.pluralsight.integration.market.exception.MarketApiException;
import com.pluralsight.integration.market.model.OnlineOrder;
import com.pluralsight.integration.market.model.OnlineOrderStatus;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class MarketApiClientTest {

    private static final String TOKEN = "mock.header.signature";

    private HttpServer server;
    private MarketApiClient client;

    private volatile int loginStatus;
    private volatile int orderStatus;
    private volatile int patchStatus;

    private volatile String loginBody;
    private volatile String orderBody;
    private volatile String patchBody;

    private volatile String lastAuthorization;
    private volatile String lastMethod;
    private volatile String lastPath;
    private volatile String lastRequestBody;

    private final AtomicInteger requests = new AtomicInteger();

    @BeforeEach
    void setUp() throws IOException {

        loginStatus = 200;
        orderStatus = 200;
        patchStatus = 200;

        loginBody = "{\"token\":\"" + TOKEN + "\"}";
        orderBody = "[" + orderJson("NEW") + "]";
        patchBody = orderJson("ACCEPTED");

        requests.set(0);

        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0),
                0
        );

        server.createContext("/", this::handleRequest);
        server.start();

        client = new MarketApiClient(
                new MarketApiConfig(
                        URI.create(
                                "http://127.0.0.1:" +
                                server.getAddress().getPort()
                        ),
                        Duration.ofSeconds(3),
                        Duration.ofSeconds(5)
                )
        );
    }

    @AfterEach
    void tearDown() {

        if (client != null) {
            client.logout();
        }

        if (server != null) {
            server.stop(0);
        }
    }

    private void handleRequest(HttpExchange exchange)
            throws IOException {

        requests.incrementAndGet();

        lastMethod = exchange.getRequestMethod();
        lastPath = exchange.getRequestURI().getPath();

        lastAuthorization = exchange.getRequestHeaders()
                .getFirst("Authorization");

        lastRequestBody = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        if (lastPath.equals("/login")) {
            respond(exchange, loginStatus, loginBody);
            return;
        }

        if (!("Bearer " + TOKEN).equals(lastAuthorization)) {
            respond(exchange, 401, "{}");
            return;
        }

        if (lastPath.equals("/pos/orders/7/status") &&
                lastMethod.equals("PATCH")) {

            respond(exchange, patchStatus, patchBody);
            return;
        }

        if (lastPath.equals("/pos/orders/7")) {

            respond(
                    exchange,
                    orderStatus,
                    orderJson("NEW")
            );

            return;
        }

        if (lastPath.equals("/pos/orders")) {
            respond(exchange, orderStatus, orderBody);
            return;
        }

        respond(exchange, 404, "{}");
    }

    private void respond(
            HttpExchange exchange,
            int status,
            String body
    ) throws IOException {

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json"
        );

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        } finally {
            exchange.close();
        }
    }

    private String orderJson(String status) {

        return """
                {
                  "orderId": 7,
                  "customerId": 12,
                  "customerName": "Test Customer",
                  "date": "2026-12-30T07:00:00",
                  "address": "100 Sample Street",
                  "city": "Seattle",
                  "state": "WA",
                  "zip": "98101",
                  "subtotal": 22.97,
                  "shippingAmount": 0.00,
                  "total": 22.97,
                  "items": [
                    {
                      "productId": 64,
                      "productName": "Berbere Spice",
                      "quantity": 1,
                      "unitPrice": 8.99,
                      "lineTotal": 8.99
                    },
                    {
                      "productId": 66,
                      "productName": "Fresh Injera",
                      "quantity": 2,
                      "unitPrice": 6.99,
                      "lineTotal": 13.98
                    }
                  ],
                  "status": "%s",
                  "statusUpdatedAt": "2026-12-30T07:01:00",
                  "statusUpdatedBy": null
                }
                """.formatted(status);
    }

    private void login() {
        client.login("mock-admin", "mock-password");
    }

    @Test
    void administratorCanAuthenticate() {

        login();

        assertTrue(client.isAuthenticated());
        assertEquals(2, requests.get());
        assertEquals("Bearer " + TOKEN, lastAuthorization);
    }

    @Test
    void invalidCredentialsAreRejected() {

        loginStatus = 401;

        MarketApiException exception = assertThrows(
                MarketApiException.class,
                this::login
        );

        assertEquals(401, exception.getStatusCode());
        assertFalse(client.isAuthenticated());
    }

    @Test
    void customerCannotEstablishPosSession() {

        orderStatus = 403;

        MarketApiException exception = assertThrows(
                MarketApiException.class,
                this::login
        );

        assertEquals(
                MarketApiError.ACCESS_DENIED,
                exception.getError()
        );

        assertFalse(client.isAuthenticated());
    }

    @Test
    void missingTokenIsRejected() {

        loginBody = "{}";

        MarketApiException exception = assertThrows(
                MarketApiException.class,
                this::login
        );

        assertEquals(
                MarketApiError.INVALID_RESPONSE,
                exception.getError()
        );

        assertFalse(client.isAuthenticated());
    }

    @Test
    void logoutClearsSession() {

        login();
        client.logout();

        assertFalse(client.isAuthenticated());
    }

    @Test
    void unauthenticatedRetrievalMakesNoRequest() {

        MarketApiException exception = assertThrows(
                MarketApiException.class,
                client::getOrders
        );

        assertEquals(401, exception.getStatusCode());
        assertEquals(0, requests.get());
    }

    @Test
    void retrievesAndDeserializesOrderList() {

        login();

        List<OnlineOrder> orders = client.getOrders();

        assertEquals(1, orders.size());

        OnlineOrder order = orders.get(0);

        assertEquals(7, order.orderId());
        assertEquals("Test Customer", order.customerName());
        assertEquals(new BigDecimal("22.97"), order.total());
        assertEquals(OnlineOrderStatus.NEW, order.status());
        assertEquals(2, order.items().size());
        assertEquals(3, order.totalQuantity());

        assertEquals(
                LocalDateTime.of(2026, 12, 30, 7, 0),
                order.date()
        );

        assertThrows(
                UnsupportedOperationException.class,
                orders::clear
        );
    }

    @Test
    void retrievesEmptyOrderList() {

        login();
        orderBody = "[]";

        assertTrue(client.getOrders().isEmpty());
    }

    @Test
    void retrievesIndividualOrder() {

        login();

        OnlineOrder order = client.getOrder(7);

        assertEquals(7, order.orderId());
        assertEquals("/pos/orders/7", lastPath);
        assertEquals("GET", lastMethod);
    }

    @Test
    void missingOrderReturnsNotFound() {

        login();

        MarketApiException exception = assertThrows(
                MarketApiException.class,
                () -> client.getOrder(999)
        );

        assertEquals(
                MarketApiError.NOT_FOUND,
                exception.getError()
        );

        assertTrue(client.isAuthenticated());
    }

    @Test
    void expiredSessionIsCleared() {

        login();
        orderStatus = 401;

        MarketApiException exception = assertThrows(
                MarketApiException.class,
                client::getOrders
        );

        assertTrue(exception.requiresAuthentication());
        assertFalse(client.isAuthenticated());
    }

    @Test
    void malformedOrderJsonIsRejected() {

        login();
        orderBody = "invalid-json";

        MarketApiException exception = assertThrows(
                MarketApiException.class,
                client::getOrders
        );

        assertEquals(
                MarketApiError.INVALID_RESPONSE,
                exception.getError()
        );
    }

    @Test
    void statusUpdateSendsAuthenticatedPatch() {

        login();

        OnlineOrder order = client.updateOrderStatus(
                7,
                OnlineOrderStatus.ACCEPTED
        );

        assertEquals(
                OnlineOrderStatus.ACCEPTED,
                order.status()
        );

        assertEquals("PATCH", lastMethod);
        assertEquals("/pos/orders/7/status", lastPath);
        assertEquals("Bearer " + TOKEN, lastAuthorization);
        assertEquals(
                "{\"status\":\"ACCEPTED\"}",
                lastRequestBody
        );
    }

    @Test
    void statusConflictRequiresRefresh() {

        login();
        patchStatus = 409;

        MarketApiException exception = assertThrows(
                MarketApiException.class,
                () -> client.updateOrderStatus(
                        7,
                        OnlineOrderStatus.ACCEPTED
                )
        );

        assertEquals(409, exception.getStatusCode());
        assertEquals(MarketApiError.CONFLICT, exception.getError());
        assertTrue(exception.isRefreshRequired());
        assertTrue(client.isAuthenticated());
    }

    @Test
    void uncertainServerFailureRequiresRefreshWithoutRetry() {

        login();
        patchStatus = 500;

        int before = requests.get();

        MarketApiException exception = assertThrows(
                MarketApiException.class,
                () -> client.updateOrderStatus(
                        7,
                        OnlineOrderStatus.ACCEPTED
                )
        );

        assertEquals(
                MarketApiError.SERVER_ERROR,
                exception.getError()
        );

        assertTrue(exception.isRefreshRequired());
        assertEquals(before + 1, requests.get());
    }
}
