
package com.pluralsight.ui.gui;

import com.pluralsight.data.ReceiptFileManager;
import com.pluralsight.model.PricingConfig;
import com.pluralsight.service.OrderService;
import com.pluralsight.service.PricingService;
import com.pluralsight.service.ReceiptFormatter;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;

public class GirarDesktopApp extends Application {

    private final BorderPane root = new BorderPane();

    private OrderView orderView;
    private ReceiptHistoryView historyView;
    private OnlineOrdersView onlineOrdersView;

    public static void main(String[] args) {

        launch(args);
    }

    @Override
    public void start(Stage stage) {

        PricingConfig pricing = PricingConfig.load();

        PricingService pricingService =
                new PricingService(pricing);

        ReceiptFormatter formatter =
                new ReceiptFormatter(pricingService);

        ReceiptFileManager files =
                new ReceiptFileManager("receipts");

        OrderService orderService =
                new OrderService(formatter, files);

        historyView = new ReceiptHistoryView(stage, files);

        orderView = new OrderView(
                stage,
                pricing,
                pricingService,
                orderService,
                historyView::showCompletedReceipt);

        onlineOrdersView = new OnlineOrdersView();

        root.setTop(createHeader());
        root.setCenter(orderView);

        Scene scene = new Scene(root, 1280, 800);

        URL stylesheet = getClass().getResource("/girar_gui.css");

        if (stylesheet == null) {
            throw new IllegalStateException("Girar stylesheet not found");
        }

        scene.getStylesheets().add(stylesheet.toExternalForm());

        stage.setTitle("Girar POS");
        stage.setMinWidth(980);
        stage.setMinHeight(650);
        stage.setScene(scene);

        registerShortcuts(scene);
        setWindowIcon(stage);

        // Protect unfinished orders
        stage.setOnCloseRequest(event -> {

            if (orderView.hasItems()
                    && !UiSupport.confirm(
                    stage,
                    "Exit Girar POS",
                    "Discard the unfinished order and exit?")) {

                event.consume();
            }
        });

        stage.show();
    }

    private void registerShortcuts(Scene scene) {

        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {

            if (root.getCenter() != orderView) {
                return;
            }

            KeyCode key = event.getCode();

            int category = switch (key) {

                case F1 -> 0;
                case F2 -> 1;
                case F3 -> 2;
                case F4 -> 3;
                case F5 -> 4;

                default -> -1;
            };

            if (category >= 0) {

                orderView.showCategory(category);
                event.consume();

            } else if (key == KeyCode.F9) {

                event.consume();
                orderView.checkout();
            }
        });
    }

    private void setWindowIcon(Stage stage) {

        URL logo = getClass()
                .getResource("/girar-round-logo.png");

        if (logo != null) {

            stage.getIcons().add(
                    new Image(logo.toExternalForm()));
        }
    }

    private HBox createHeader() {

        Label brand = new Label("Girar Bar & Restaurant");
        brand.getStyleClass().add("brand");

        Label subtitle = new Label("REGISTER");
        subtitle.getStyleClass().add("brand-subtitle");

        VBox identity = new VBox(2, brand, subtitle);

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        Button order = new Button("Order");
        Button history = new Button("Receipt History");
        Button onlineOrders = new Button("Online Orders");

        order.getStyleClass().add("nav-active");

        order.setOnAction(event -> {

            root.setCenter(orderView);

            setActiveNavigation(
                    order,
                    order,
                    history,
                    onlineOrders
            );
        });

        history.setOnAction(event -> {

            root.setCenter(historyView);

            historyView.refresh();

            setActiveNavigation(
                    history,
                    order,
                    history,
                    onlineOrders
            );
        });

        onlineOrders.setOnAction(event -> {

            root.setCenter(onlineOrdersView);

            setActiveNavigation(
                    onlineOrders,
                    order,
                    history,
                    onlineOrders
            );
        });

        HBox header = new HBox(14);

        URL logo = getClass()
                .getResource("/girar-round-logo.png");

        if (logo != null) {

            ImageView mark = new ImageView(
                    new Image(logo.toExternalForm()));

            mark.setFitWidth(52);
            mark.setFitHeight(52);
            mark.setPreserveRatio(true);
            mark.setSmooth(true);

            header.getChildren().add(mark);
        }

        header.getChildren().addAll(
                identity, space, order, history, onlineOrders);

        header.getStyleClass().add("header");

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(8, 18, 8, 18));

        return header;
    }

    private void setActiveNavigation(
            Button activeButton,
            Button... navigationButtons) {

        for (Button button : navigationButtons) {

            button.getStyleClass().remove("nav-active");
        }

        activeButton.getStyleClass().add("nav-active");
    }
}
