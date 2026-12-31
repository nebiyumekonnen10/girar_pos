
package com.pluralsight.ui.gui;

import com.pluralsight.integration.market.client.MarketApiClient;
import com.pluralsight.integration.market.config.MarketApiConfig;
import com.pluralsight.integration.market.exception.MarketApiException;
import com.pluralsight.integration.market.model.OnlineOrder;
import com.pluralsight.integration.market.model.OnlineOrderItem;
import com.pluralsight.integration.market.model.OnlineOrderStatus;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OnlineOrdersView extends BorderPane {

    private static final String ALL_ORDERS = "All Orders";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "MMM d, yyyy h:mm a",
                    Locale.US
            );

    private static final DateTimeFormatter STATUS_DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "MMM d, yyyy h:mm:ss a",
                    Locale.US
            );

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(Locale.US);

    private final Label connectionStatus =
            new Label("Not connected");

    private final Label queueMessage = new Label();

    private final Button signInButton =
            new Button("Sign In");

    private final Button signOutButton =
            new Button("Sign Out");

    private final Button refreshButton =
            new Button("Refresh");

    private final ComboBox<String> statusFilter =
            new ComboBox<>();

    private final ListView<OnlineOrder> orderList =
            new ListView<>();

    private final List<OnlineOrder> allOrders =
            new ArrayList<>();

    private final Map<OnlineOrderStatus, Label> statusCounts =
            new EnumMap<>(OnlineOrderStatus.class);

    private final VBox detailsPanel = new VBox(12);

    private MarketApiClient apiClient;

    private boolean busy;
    private boolean authenticated;
    private boolean refreshRequired = true;
    private Button statusActionButton;
    private boolean confirming;
    private final Timeline autoRefresh = new Timeline(
            new KeyFrame(Duration.seconds(15), event -> {
                if (authenticated && !busy && !confirming && getScene() != null) {
                    refreshOrders();
                }
            }));

    public OnlineOrdersView() {

        setPadding(new Insets(18));

        setTop(createOverview());
        setCenter(createWorkspace());

        updateSessionControls();
        autoRefresh.setCycleCount(Animation.INDEFINITE);
        // The view is detached when the register or receipt history is opened.
        sceneProperty().addListener((observable, previous, current) -> {
            if (current == null) {
                autoRefresh.stop();
            } else {
                autoRefresh.playFromStart();
                if (authenticated && !busy && !confirming) {
                    refreshOrders();
                }
            }
        });
    }

    private VBox createOverview() {

        Label heading = new Label("Online Orders");
        heading.getStyleClass().add("heading");

        Label description = new Label(
                "Manage customer orders from Girar Market | Auto refresh: 15s"
        );

        description.getStyleClass().add("caption");
        connectionStatus.getStyleClass().add("caption");

        VBox identity = new VBox(4, heading, description);

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        signInButton.getStyleClass().add("primary");

        signInButton.setOnAction(
                event -> showLoginDialog()
        );

        signOutButton.setOnAction(
                event -> signOut()
        );

        refreshButton.setOnAction(
                event -> refreshOrders()
        );

        HBox titleBar = new HBox(
                12,
                identity,
                space,
                connectionStatus,
                refreshButton,
                signInButton,
                signOutButton
        );

        titleBar.setAlignment(Pos.CENTER_LEFT);

        HBox summary = new HBox(10);

        for (OnlineOrderStatus status
                : OnlineOrderStatus.values()) {

            VBox card = createStatusCard(status);

            HBox.setHgrow(card, Priority.ALWAYS);

            summary.getChildren().add(card);
        }

        VBox overview = new VBox(14, titleBar, summary);

        overview.setPadding(new Insets(0, 0, 16, 0));

        return overview;
    }

    private VBox createStatusCard(
            OnlineOrderStatus status) {

        Label title = new Label(status.displayName());
        title.getStyleClass().add("caption");

        Label count = new Label("0");
        count.getStyleClass().add("total");

        statusCounts.put(status, count);

        VBox card = new VBox(6, title, count);

        card.getStyleClass().add("panel");
        card.setPadding(new Insets(12));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinWidth(0);

        card.setOnMouseClicked(event -> {

            if (authenticated && !busy) {

                String selected = statusFilter.getValue();

                if (status.displayName().equals(selected)) {

                    statusFilter.setValue(ALL_ORDERS);

                } else {

                    statusFilter.setValue(
                            status.displayName()
                    );
                }
            }
        });

        return card;
    }

    private HBox createWorkspace() {

        Label queueHeading = new Label("Order Queue");
        queueHeading.getStyleClass().add("heading");

        statusFilter.getItems().add(ALL_ORDERS);

        for (OnlineOrderStatus status
                : OnlineOrderStatus.values()) {

            statusFilter.getItems().add(
                    status.displayName()
            );
        }

        statusFilter.setValue(ALL_ORDERS);
        statusFilter.setMaxWidth(Double.MAX_VALUE);

        statusFilter.setOnAction(
                event -> applyStatusFilter()
        );

        queueMessage.getStyleClass().add("caption");
        queueMessage.setWrapText(true);
        queueMessage.setVisible(false);
        queueMessage.setManaged(false);

        updateQueuePlaceholder(
                "Sign in to Girar Market to retrieve orders."
        );

        configureOrderCells();

        // Update the details whenever an order is selected.
        orderList.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, previous, selected) ->
                                showOrderDetails(selected)
                );

        VBox.setVgrow(orderList, Priority.ALWAYS);

        VBox queuePanel = new VBox(
                12,
                queueHeading,
                statusFilter,
                queueMessage,
                orderList
        );

        queuePanel.getStyleClass().add("panel");
        queuePanel.setPadding(new Insets(14));
        queuePanel.setPrefWidth(330);
        queuePanel.setMinWidth(280);

        configureDetailsPanel();

        HBox.setHgrow(detailsPanel, Priority.ALWAYS);

        return new HBox(14, queuePanel, detailsPanel);
    }

    private void configureOrderCells() {

        orderList.setCellFactory(list ->

                new ListCell<OnlineOrder>() {

                    @Override
                    protected void updateItem(
                            OnlineOrder order,
                            boolean empty) {

                        super.updateItem(order, empty);

                        setText(null);
                        setGraphic(null);

                        if (empty || order == null) {
                            return;
                        }

                        Label orderNumber = new Label(
                                "Order #" + order.orderId()
                        );

                        orderNumber.getStyleClass()
                                .add("line-name");

                        Label amount = new Label(
                                currency.format(order.total())
                        );

                        amount.getStyleClass()
                                .add("line-amount");

                        Region space = new Region();

                        HBox.setHgrow(
                                space,
                                Priority.ALWAYS
                        );

                        HBox top = new HBox(
                                8,
                                orderNumber,
                                space,
                                amount
                        );

                        top.setAlignment(Pos.CENTER_LEFT);

                        Label customer = new Label(
                                order.customerName()
                        );

                        customer.setWrapText(true);

                        Label status = new Label(
                                order.status().displayName()
                                        + " | "
                                        + order.totalQuantity()
                                        + " items"
                        );

                        status.getStyleClass().add("caption");

                        Label date = new Label(
                                formatDate(order.date())
                        );

                        date.getStyleClass().add("caption");

                        VBox cell = new VBox(
                                5,
                                top,
                                customer,
                                status,
                                date
                        );

                        cell.setPadding(new Insets(4));

                        setGraphic(cell);
                    }
                }
        );
    }

    private void configureDetailsPanel() {

        statusActionButton = null;

        if (!detailsPanel.getStyleClass()
                .contains("panel")) {

            detailsPanel.getStyleClass().add("panel");
        }

        detailsPanel.setPadding(new Insets(18));
        detailsPanel.setMaxWidth(Double.MAX_VALUE);
        detailsPanel.setMinWidth(0);

        Label heading = new Label("Order Details");
        heading.getStyleClass().add("heading");

        Label message = new Label(
                "Select an online order to view its details."
        );

        message.getStyleClass().add("caption");
        message.setWrapText(true);

        detailsPanel.getChildren().setAll(
                heading,
                message
        );
    }

    private void showOrderDetails(OnlineOrder order) {

        statusActionButton = null;

        if (!authenticated || order == null) {

            configureDetailsPanel();
            return;
        }

        Label heading = new Label("Order Details");
        heading.getStyleClass().add("heading");

        Label orderNumber = new Label(
                "Order #" + order.orderId()
        );

        orderNumber.getStyleClass().add("heading");

        Label date = createCaption(
                formatDate(order.date())
        );

        VBox identity = new VBox(
                5,
                orderNumber,
                date
        );

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        Label status = createStatusLabel(
                order.status()
        );

        HBox orderHeader = new HBox(
                12,
                identity,
                space,
                status
        );

        orderHeader.setAlignment(Pos.CENTER_LEFT);

        VBox customerSection =
                createCustomerSection(order);

        VBox productsSection =
                createProductsSection(order);

        VBox totalsSection =
                createTotalsSection(order);

        VBox statusSection =
                createStatusSection(order);

        VBox content = new VBox(
                16,
                orderHeader,
                new Separator(),
                customerSection,
                new Separator(),
                productsSection,
                new Separator(),
                totalsSection,
                new Separator(),
                statusSection
        );

        content.setPadding(new Insets(4, 10, 10, 4));
        content.setMinWidth(0);
        content.setMaxWidth(Double.MAX_VALUE);

        // Keep large orders accessible without resizing the window.
        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setPannable(true);

        scrollPane.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-background: transparent;"
        );

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        detailsPanel.getChildren().setAll(
                heading,
                scrollPane
        );
        if (statusActionButton != null) {
            detailsPanel.getChildren().add(statusActionButton);
        }
    }

    private VBox createCustomerSection(
            OnlineOrder order) {

        Label customerHeading =
                createSectionHeading("Customer Information");

        Label customerName = new Label(
                order.customerName()
        );

        customerName.setWrapText(true);

        customerName.getStyleClass()
                .add("line-name");

        Label customerId = createCaption(
                "Customer ID: " + order.customerId()
        );

        VBox customer = new VBox(
                5,
                customerHeading,
                customerName,
                customerId
        );

        customer.setMinWidth(0);

        Label addressHeading =
                createSectionHeading("Fulfillment");

        VBox address = new VBox(5, addressHeading);

        if (order.isPickup()) {

            Label pickup = new Label("Store Pickup");
            pickup.getStyleClass().add("line-name");

            Label instructions = createCaption(
                    "Customer will collect this order in store."
            );

            address.getChildren().addAll(
                    pickup,
                    instructions
            );

        } else {

            Label delivery = new Label("Delivery Address");
            delivery.getStyleClass().add("line-name");

            Label destination = new Label(
                    order.formattedAddress()
            );

            destination.setWrapText(true);

            address.getChildren().addAll(
                    delivery,
                    destination
            );
        }

        address.setMinWidth(0);

        customer.setMaxWidth(Double.MAX_VALUE);
        address.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(customer, Priority.ALWAYS);
        HBox.setHgrow(address, Priority.ALWAYS);

        HBox information = new HBox(
                24,
                customer,
                address
        );

        information.setAlignment(Pos.TOP_LEFT);

        return new VBox(8, information);
    }

    private VBox createProductsSection(
            OnlineOrder order) {

        Label heading =
                createSectionHeading("Purchased Products");

        Label quantity = createCaption(
                order.items().size()
                        + " product lines | "
                        + order.totalQuantity()
                        + " total items"
        );

        GridPane products = new GridPane();

        products.setHgap(12);
        products.setVgap(12);
        products.setPadding(new Insets(8, 0, 8, 0));

        ColumnConstraints productColumn =
                new ColumnConstraints();

        productColumn.setHgrow(Priority.ALWAYS);
        productColumn.setMinWidth(80);
        productColumn.setPercentWidth(46);

        ColumnConstraints quantityColumn =
                new ColumnConstraints();

        quantityColumn.setPercentWidth(12);

        ColumnConstraints priceColumn =
                new ColumnConstraints();

        priceColumn.setPercentWidth(21);

        ColumnConstraints totalColumn =
                new ColumnConstraints();

        totalColumn.setPercentWidth(21);

        products.getColumnConstraints().addAll(
                productColumn,
                quantityColumn,
                priceColumn,
                totalColumn
        );

        products.add(
                createCaption("Product"),
                0, 0
        );

        products.add(
                createRightAlignedLabel("Qty", true),
                1, 0
        );

        products.add(
                createRightAlignedLabel("Price", true),
                2, 0
        );

        products.add(
                createRightAlignedLabel("Total", true),
                3, 0
        );

        products.add(
                new Separator(),
                0, 1, 4, 1
        );

        int row = 2;

        // Restaurant lines contain customization details.
        // Grocery lines retain their original product names.
        List<OnlineOrderItem> restaurantItems = order.items()
                .stream()
                .filter(OnlineOrderItem::hasCustomization)
                .toList();

        List<OnlineOrderItem> groceryItems = order.items()
                .stream()
                .filter(item -> !item.hasCustomization())
                .toList();

        if (!restaurantItems.isEmpty()) {

            products.add(
                    createSectionHeading("Restaurant Items"),
                    0, row++, 4, 1
            );

            for (OnlineOrderItem item : restaurantItems) {
                addProductRow(products, item, row++);
            }
        }

        if (!groceryItems.isEmpty()) {

            if (!restaurantItems.isEmpty()) {
                products.add(new Separator(), 0, row++, 4, 1);
            }

            products.add(
                    createSectionHeading("Grocery Items"),
                    0, row++, 4, 1
            );

            for (OnlineOrderItem item : groceryItems) {
                addProductRow(products, item, row++);
            }
        }

        if (order.items().isEmpty()) {

            products.add(
                    createCaption(
                            "No products found for this order."
                    ),
                    0, row, 4, 1
            );
        }

        return new VBox(
                8,
                heading,
                quantity,
                products
        );
    }

    private void addProductRow(
            GridPane products,
            OnlineOrderItem item,
            int row) {

        Label name = new Label(item.displayName());

        name.getStyleClass().add("line-name");
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);

        VBox description = new VBox(4, name);

        description.setMinWidth(0);
        description.setMaxWidth(Double.MAX_VALUE);

        for (String detail : item.preparationDetails()) {

            boolean preparation = detail.equalsIgnoreCase("Mild")
                    || detail.equalsIgnoreCase("Regular")
                    || detail.equalsIgnoreCase("Extra Spicy");

            Label label = createCaption(
                    preparation
                            ? "Preparation: " + detail
                            : detail
            );

            label.setMaxWidth(Double.MAX_VALUE);

            if (detail.startsWith("Extra ") && !preparation) {
                label.setStyle(
                        "-fx-font-weight: bold;"
                                + "-fx-text-fill: #80521B;"
                );
            }

            description.getChildren().add(label);
        }

        products.add(description, 0, row);

        Label quantity = createRightAlignedLabel(
                Integer.toString(item.quantity()),
                false
        );

        Label price = createRightAlignedLabel(
                currency.format(item.unitPrice()),
                false
        );

        Label total = createRightAlignedLabel(
                currency.format(item.lineTotal()),
                false
        );

        javafx.scene.layout.GridPane.setValignment(
                quantity, javafx.geometry.VPos.TOP
        );

        javafx.scene.layout.GridPane.setValignment(
                price, javafx.geometry.VPos.TOP
        );

        javafx.scene.layout.GridPane.setValignment(
                total, javafx.geometry.VPos.TOP
        );

        products.add(quantity, 1, row);
        products.add(price, 2, row);
        products.add(total, 3, row);
    }

    private VBox createTotalsSection(
            OnlineOrder order) {

        HBox subtotal = createAmountRow(
                "Subtotal",
                currency.format(order.subtotal()),
                false
        );

        HBox shipping = createAmountRow(
                order.isPickup() ? "Pickup Fee" : "Shipping",
                currency.format(order.shippingAmount()),
                false
        );

        HBox total = createAmountRow(
                "Order Total",
                currency.format(order.total()),
                true
        );

        return new VBox(
                10,
                subtotal,
                shipping,
                new Separator(),
                total
        );
    }

    private VBox createStatusSection(
            OnlineOrder order) {

        Label heading =
                createSectionHeading("Order Status");

        Label currentStatus = createStatusLabel(
                order.status()
        );

        Label updated = createCaption(
                "Last updated: "
                        + formatStatusDate(order.statusUpdatedAt())
        );

        String employee = order.statusUpdatedBy() == null
                ? "Updated by: Not recorded"
                : "Updated by employee #"
                + order.statusUpdatedBy();

        Label updatedBy = createCaption(employee);

        VBox section = new VBox(
                8,
                heading,
                currentStatus,
                updated,
                updatedBy
        );

        if (order.isCompleted()) {

            Label completed = createCaption(
                    "This order has been completed."
            );

            section.getChildren().add(completed);
        } else {
            String action = switch (order.status()) {
                case NEW -> "Accept Order";
                case ACCEPTED -> "Start Preparing";
                case PREPARING -> "Mark as Ready";
                case READY -> "Complete Order";
                case COMPLETED -> throw new IllegalStateException();
            };
            Button button = new Button(action);
            button.getStyleClass().add("primary");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setDisable(busy || refreshRequired || !authenticated);
            button.setOnAction(event -> updateOrderStatus(order));
            statusActionButton = button;
        }

        section.setPadding(new Insets(12));

        section.setStyle(
                "-fx-background-color: #EEEAE1;"
                        + "-fx-background-radius: 4;"
        );

        return section;
    }

    private Label createSectionHeading(String text) {

        Label label = new Label(text);

        label.getStyleClass().add("line-name");
        label.setStyle("-fx-font-weight: bold;");
        label.setWrapText(true);

        return label;
    }

    private Label createCaption(String text) {

        Label label = new Label(text);

        label.getStyleClass().add("caption");
        label.setWrapText(true);

        return label;
    }

    private Label createRightAlignedLabel(
            String text,
            boolean caption) {

        Label label = caption
                ? createCaption(text)
                : new Label(text);

        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(Pos.CENTER_RIGHT);

        return label;
    }

    private HBox createAmountRow(
            String description,
            String amount,
            boolean total) {

        Label title = new Label(description);
        Label value = new Label(amount);

        if (total) {

            title.getStyleClass().add("heading");
            value.getStyleClass().add("total");

        } else {

            title.getStyleClass().add("caption");
        }

        Region space = new Region();

        HBox.setHgrow(space, Priority.ALWAYS);

        HBox row = new HBox(
                10,
                title,
                space,
                value
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private Label createStatusLabel(
            OnlineOrderStatus status) {

        Label label = new Label(
                status.displayName()
        );

        String background = switch (status) {

            case NEW -> "#E8EEF7";
            case ACCEPTED -> "#E4EDE5";
            case PREPARING -> "#F5E8D1";
            case READY -> "#E0EFE8";
            case COMPLETED -> "#E3E9E1";
        };

        String foreground = switch (status) {

            case NEW -> "#345A87";
            case ACCEPTED -> "#345A3C";
            case PREPARING -> "#80521B";
            case READY -> "#236348";
            case COMPLETED -> "#2C5F34";
        };

        label.setStyle(
                "-fx-background-color: " + background + ";"
                        + "-fx-text-fill: " + foreground + ";"
                        + "-fx-background-radius: 4;"
                        + "-fx-padding: 6 10 6 10;"
                        + "-fx-font-weight: bold;"
        );

        return label;
    }

    private String formatDate(LocalDateTime date) {

        return date == null
                ? "Not recorded"
                : date.format(DATE_FORMAT);
    }

    private String formatStatusDate(LocalDateTime date) {

        return date == null
                ? "Not recorded"
                : date.format(STATUS_DATE_FORMAT);
    }

    private void showLoginDialog() {

        if (busy || authenticated) {
            return;
        }

        Dialog<Void> dialog = new Dialog<>();

        dialog.setTitle("Girar Market");
        dialog.setHeaderText("Connect to Girar Market");
        dialog.initOwner(getScene().getWindow());

        dialog.getDialogPane()
                .getStylesheets()
                .addAll(getScene().getStylesheets());

        ButtonType loginType = new ButtonType(
                "Sign In",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                loginType,
                ButtonType.CANCEL
        );

        Label description = new Label(
                "Sign in using your administrator account."
        );

        description.getStyleClass().add("caption");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Label errorLabel = new Label();

        errorLabel.getStyleClass().add("danger");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Label securityNote = new Label(
                "Credentials are not saved by Girar POS."
        );

        securityNote.getStyleClass().add("caption");

        VBox content = new VBox(
                10,
                description,
                new Label("Username"),
                username,
                new Label("Password"),
                password,
                errorLabel,
                securityNote
        );

        content.setPadding(new Insets(14));
        content.setPrefWidth(350);

        dialog.getDialogPane().setContent(content);

        Button loginButton = (Button) dialog
                .getDialogPane()
                .lookupButton(loginType);

        Button cancelButton = (Button) dialog
                .getDialogPane()
                .lookupButton(ButtonType.CANCEL);

        loginButton.getStyleClass().add("primary");

        Runnable updateLoginButton = () ->
                loginButton.setDisable(
                        busy
                                || username.getText().isBlank()
                                || password.getText().isEmpty()
                );

        username.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateLoginButton.run()
        );

        password.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateLoginButton.run()
        );

        updateLoginButton.run();

        loginButton.addEventFilter(
                ActionEvent.ACTION,
                event -> {

                    event.consume();

                    if (busy
                            || username.getText().isBlank()
                            || password.getText().isEmpty()) {
                        return;
                    }

                    errorLabel.setVisible(false);
                    errorLabel.setManaged(false);

                    authenticate(
                            username,
                            password,
                            errorLabel,
                            loginButton,
                            cancelButton,
                            dialog
                    );
                }
        );

        dialog.setOnCloseRequest(event -> {

            if (busy) {
                event.consume();
            }
        });

        dialog.setOnShown(event ->
                username.requestFocus()
        );

        dialog.showAndWait();

        password.clear();
        username.clear();
    }

    private void authenticate(
            TextField username,
            PasswordField password,
            Label errorLabel,
            Button loginButton,
            Button cancelButton,
            Dialog<Void> dialog) {

        if (busy || authenticated) {
            return;
        }

        String enteredUsername =
                username.getText().trim();

        String enteredPassword =
                password.getText();

        busy = true;

        username.setDisable(true);
        password.setDisable(true);
        loginButton.setDisable(true);
        cancelButton.setDisable(true);

        loginButton.setText("Signing In...");

        setConnectionStatus("Connecting...", false);

        updateSessionControls();

        Task<MarketApiClient> loginTask = new Task<>() {

            @Override
            protected MarketApiClient call() {

                MarketApiClient client =
                        new MarketApiClient(
                                MarketApiConfig.load()
                        );

                client.login(
                        enteredUsername,
                        enteredPassword
                );

                return client;
            }
        };

        loginTask.setOnSucceeded(event -> {

            apiClient = loginTask.getValue();

            authenticated = true;
            busy = false;

            password.clear();

            setConnectionStatus("Connected", false);

            updateSessionControls();

            dialog.close();

            refreshOrders();
        });

        loginTask.setOnFailed(event -> {

            apiClient = null;

            authenticated = false;
            busy = false;

            Throwable error = loginTask.getException();

            String message =
                    "Unable to connect to Girar Market. "
                            + "Please try again.";

            if (error instanceof MarketApiException apiError) {

                message = switch (apiError.getError()) {

                    case AUTHENTICATION ->
                            "Incorrect username or password. "
                                    + "Please try again.";

                    case ACCESS_DENIED ->
                            "Administrator access is required.";

                    case CONNECTION, TIMEOUT ->
                            "Cannot connect to Girar Market. "
                                    + "Check the server and try again.";

                    default ->
                            apiError.getMessage();
                };

            } else if (
                    error instanceof IllegalArgumentException) {

                message =
                        "Invalid Girar Market API configuration.";
            }

            errorLabel.setText(message);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);

            username.setDisable(false);
            password.setDisable(false);
            cancelButton.setDisable(false);

            loginButton.setText("Sign In");

            password.clear();
            loginButton.setDisable(true);

            password.requestFocus();

            setConnectionStatus("Not connected", true);

            updateSessionControls();

            dialog.getDialogPane()
                    .getScene()
                    .getWindow()
                    .sizeToScene();
        });

        startWorker(
                loginTask,
                "girar-market-login"
        );
    }

    private void refreshOrders() {

        if (!authenticated || busy || confirming || apiClient == null) {
            return;
        }

        busy = true;

        refreshRequired = true;
        setConnectionStatus("Refreshing...", false);

        setQueueMessage("", false);

        updateQueuePlaceholder(
                "Loading online orders..."
        );

        updateSessionControls();

        MarketApiClient client = apiClient;

        Task<List<OnlineOrder>> refreshTask =
                new Task<>() {

                    @Override
                    protected List<OnlineOrder> call() {

                        return client.getOrders();
                    }
                };

        refreshTask.setOnSucceeded(event -> {

            busy = false;
            refreshRequired = false;

            List<OnlineOrder> latest = refreshTask.getValue().stream()
                    .sorted(Comparator.comparingInt(OnlineOrder::orderId).reversed())
                    .toList();
            boolean changed = !allOrders.equals(latest);
            if (changed) {
                allOrders.clear();
                allOrders.addAll(latest);
                updateStatusCounts();
                applyStatusFilter();
            } else if (allOrders.isEmpty()) {
                applyStatusFilter();
            }

            setConnectionStatus("Connected", false);

            setQueueMessage("", false);

            updateSessionControls();
        });

        refreshTask.setOnFailed(event -> {

            busy = false;
            refreshRequired = true;

            Throwable error =
                    refreshTask.getException();

            if (error instanceof MarketApiException apiError
                    && apiError.requiresAuthentication()) {

                signOut();

                setConnectionStatus(
                        "Session expired",
                        true
                );

                setQueueMessage(
                        "Please sign in again.",
                        true
                );

                return;
            }

            setConnectionStatus(
                    "Connection unavailable",
                    true
            );

            String message =
                    "Unable to refresh orders. "
                            + "Please try again.";

            if (error instanceof MarketApiException apiError) {

                message = apiError.getMessage();
            }

            if (!allOrders.isEmpty()) {

                message += " Showing last retrieved orders. Status actions are disabled until refresh succeeds.";
            }

            setQueueMessage(message, true);

            updateQueuePlaceholder(message);

            updateSessionControls();
        });

        startWorker(
                refreshTask,
                "girar-market-refresh"
        );
    }

    private boolean confirmStatusUpdate(OnlineOrder order,
                                        OnlineOrderStatus next) {
        String heading = switch (next) {
            case ACCEPTED -> "Accept Order #" + order.orderId() + "?";
            case PREPARING -> "Start Preparing Order #" + order.orderId() + "?";
            case READY -> "Mark Order #" + order.orderId() + " as Ready?";
            case COMPLETED -> "Complete Order #" + order.orderId() + "?";
            case NEW -> throw new IllegalArgumentException("Invalid next status");
        };

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Girar POS");
        dialog.setHeaderText(heading);
        dialog.initOwner(getScene().getWindow());
        dialog.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());

        HBox transition = new HBox(12, createStatusLabel(order.status()),
                new Label("→"), createStatusLabel(next));
        transition.setAlignment(Pos.CENTER);
        Label note = createCaption(next == OnlineOrderStatus.COMPLETED
                ? "Completed orders cannot be reopened."
                : "Confirm that you want to advance this order to the next status.");
        VBox content = new VBox(12, transition, note);
        content.setPadding(new Insets(12));
        content.setPrefWidth(360);
        dialog.getDialogPane().setContent(content);

        ButtonType confirm = new ButtonType("Confirm", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, confirm);
        Button confirmButton = (Button) dialog.getDialogPane().lookupButton(confirm);
        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        confirmButton.getStyleClass().add("primary");
        confirmButton.setDefaultButton(false);
        cancelButton.setDefaultButton(true);
        dialog.setOnShown(event -> cancelButton.requestFocus());

        return dialog.showAndWait().filter(confirm::equals).isPresent();
    }

    private void updateOrderStatus(OnlineOrder order) {
        if (busy || refreshRequired || !authenticated || apiClient == null) {
            return;
        }
        OnlineOrder selected = orderList.getSelectionModel().getSelectedItem();
        if (selected == null || !selected.equals(order)) {
            return;
        }
        OnlineOrderStatus next = order.status().nextStatus().orElse(null);
        if (next == null) {
            return;
        }

        boolean confirmed;
        confirming = true;
        try {
            confirmed = confirmStatusUpdate(order, next);
        } finally {
            confirming = false;
        }
        if (!confirmed) {
            return;
        }

        // Recheck the session and selection after the modal dialog closes.
        if (busy || refreshRequired || !authenticated || apiClient == null
                || !order.equals(orderList.getSelectionModel().getSelectedItem())) {
            return;
        }

        busy = true;
        refreshRequired = true;
        setConnectionStatus("Updating order...", false);
        setQueueMessage("", false);
        updateSessionControls();
        MarketApiClient client = apiClient;
        Task<OnlineOrder> task = new Task<>() {
            @Override
            protected OnlineOrder call() {
                return client.updateOrderStatus(order.orderId(), next);
            }
        };
        task.setOnSucceeded(event -> {
            OnlineOrder updated = task.getValue();
            busy = false;
            refreshRequired = false;
            allOrders.replaceAll(existing -> existing.orderId() == updated.orderId()
                    ? updated : existing);
            updateStatusCounts();
            // Keep the processed order visible when it leaves its old filter.
            if (!ALL_ORDERS.equals(statusFilter.getValue())) {
                statusFilter.setValue(updated.status().displayName());
            }
            applyStatusFilter();
            orderList.getSelectionModel().select(updated);
            showOrderDetails(updated);
            setConnectionStatus("Connected", false);
            setQueueMessage("Order #" + updated.orderId() + " updated to "
                    + updated.status().displayName() + ".", false);
            updateSessionControls();
        });
        task.setOnFailed(event -> {
            busy = false;
            Throwable error = task.getException();
            if (error instanceof MarketApiException apiError
                    && apiError.requiresAuthentication()) {
                signOut();
                setConnectionStatus("Session expired", true);
                setQueueMessage("Please sign in again.", true);
                return;
            }
            // Do not retry a write whose outcome may be unknown.
            setConnectionStatus("Refresh required", true);
            setQueueMessage("Status update could not be confirmed. "
                    + "Refresh orders before trying again.", true);
            showOrderDetails(order);
            updateSessionControls();
        });
        startWorker(task, "girar-market-status-update");
    }

    private void updateStatusCounts() {

        for (OnlineOrderStatus status
                : OnlineOrderStatus.values()) {

            long count = allOrders.stream()
                    .filter(order -> order.status() == status)
                    .count();

            statusCounts.get(status).setText(
                    Long.toString(count)
            );
        }
    }

    private void applyStatusFilter() {

        if (!authenticated) {
            return;
        }

        OnlineOrder selectedOrder =
                orderList.getSelectionModel()
                        .getSelectedItem();

        Integer selectedId = selectedOrder == null
                ? null
                : selectedOrder.orderId();

        String filter = statusFilter.getValue();

        List<OnlineOrder> filteredOrders =
                allOrders.stream()
                        .filter(order ->
                                filter == null
                                        || ALL_ORDERS.equals(filter)
                                        || order.status()
                                        .displayName()
                                        .equals(filter)
                        )
                        .toList();

        orderList.getSelectionModel().clearSelection();

        orderList.getItems().setAll(filteredOrders);

        if (filteredOrders.isEmpty()) {

            updateQueuePlaceholder(
                    allOrders.isEmpty()
                            ? "No online orders received yet."
                            : "No orders with this status."
            );

            configureDetailsPanel();
            return;
        }

        OnlineOrder restoredOrder = null;

        if (selectedId != null) {

            restoredOrder = filteredOrders.stream()
                    .filter(order ->
                            order.orderId() == selectedId
                    )
                    .findFirst()
                    .orElse(null);
        }

        // Restore selection using the latest API response.
        if (restoredOrder != null) {

            orderList.getSelectionModel()
                    .select(restoredOrder);

            showOrderDetails(restoredOrder);

        } else {

            configureDetailsPanel();
        }
    }

    private void signOut() {

        if (busy) {
            return;
        }

        if (apiClient != null) {

            apiClient.logout();
            apiClient = null;
        }

        authenticated = false;
        refreshRequired = true;

        allOrders.clear();

        orderList.getSelectionModel().clearSelection();
        orderList.getItems().clear();

        statusFilter.setValue(ALL_ORDERS);

        for (Label count : statusCounts.values()) {
            count.setText("0");
        }

        configureDetailsPanel();

        setConnectionStatus("Not connected", false);

        setQueueMessage("", false);

        updateQueuePlaceholder(
                "Sign in to Girar Market to retrieve orders."
        );

        updateSessionControls();
    }

    private void updateSessionControls() {

        signInButton.setVisible(!authenticated);
        signInButton.setManaged(!authenticated);
        signInButton.setDisable(busy);

        signOutButton.setVisible(authenticated);
        signOutButton.setManaged(authenticated);
        signOutButton.setDisable(busy);

        refreshButton.setVisible(authenticated);
        refreshButton.setManaged(authenticated);
        refreshButton.setDisable(busy);

        statusFilter.setDisable(
                !authenticated || busy
        );

        orderList.setDisable(
                !authenticated || busy
        );

        if (statusActionButton != null) {
            statusActionButton.setDisable(busy || refreshRequired || !authenticated);
        }
    }

    private void setConnectionStatus(
            String message,
            boolean error) {

        connectionStatus.setText(message);

        connectionStatus.getStyleClass()
                .remove("danger");

        if (error) {

            connectionStatus.getStyleClass()
                    .add("danger");
        }
    }

    private void setQueueMessage(
            String message,
            boolean error) {

        queueMessage.setText(message);

        queueMessage.getStyleClass()
                .remove("danger");

        if (error) {

            queueMessage.getStyleClass()
                    .add("danger");
        }

        boolean visible = !message.isBlank();

        queueMessage.setVisible(visible);
        queueMessage.setManaged(visible);
    }

    private void updateQueuePlaceholder(String message) {

        Label placeholder = new Label(message);

        placeholder.getStyleClass().add("caption");
        placeholder.setWrapText(true);

        orderList.setPlaceholder(placeholder);
    }

    private void startWorker(
            Task<?> task,
            String threadName) {

        Thread worker = new Thread(task, threadName);

        worker.setDaemon(true);
        worker.start();
    }
}
