
package com.pluralsight.ui.gui;

import com.pluralsight.model.*;
import com.pluralsight.model.MenuItem;
import com.pluralsight.service.OrderService;
import com.pluralsight.service.PricingService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.FileAlreadyExistsException;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class OrderView extends BorderPane {

    private final Window owner;
    private final PricingConfig pricing;
    private final PricingService pricingService;
    private final OrderService orderService;
    private final ItemEditor editor;
    private final Consumer<File> receiptSaved;

    private Order order = new Order();

    private final VBox menuItems = new VBox(12);
    private final ToggleButton[] tabs = new ToggleButton[5];

    private final VBox cart = new VBox(0);
    private final ScrollPane cartScroll = new ScrollPane(cart);

    private final Label itemCount = UiSupport.caption("0 items");
    private final Label total = new Label("$0.00");
    private final Label status = UiSupport.caption("");

    private final Button checkout = new Button("Checkout");
    private final Button cancel = new Button("Cancel order");

    public OrderView(Window owner,
                     PricingConfig pricing,
                     PricingService pricingService,
                     OrderService orderService,
                     Consumer<File> receiptSaved) {

        this.owner = owner;
        this.pricing = pricing;
        this.pricingService = pricingService;
        this.orderService = orderService;
        this.receiptSaved = receiptSaved;

        editor = new ItemEditor(owner, pricing, pricingService);

        SplitPane split = new SplitPane(
                createMenu(), createCart());

        split.setDividerPositions(0.60);

        setCenter(split);

        refresh();
    }

    public boolean hasItems() {

        return !order.isEmpty();
    }

    private VBox createMenu() {

        VBox menu = new VBox(10);

        menu.getStyleClass().add("menu-panel");
        menu.setPadding(new Insets(14));

        ToggleGroup group = new ToggleGroup();

        HBox bar = new HBox();

        bar.getStyleClass().add("category-bar");

        String[] names = {
                "All items",
                "Signatures",
                "Platters",
                "Drinks",
                "Sides"
        };

        for (int i = 0; i < names.length; i++) {

            final int category = i;

            ToggleButton tab = new ToggleButton(names[i]);

            tabs[i] = tab;

            tab.setToggleGroup(group);
            tab.getStyleClass().add("category-tab");
            tab.setMaxWidth(Double.MAX_VALUE);

            HBox.setHgrow(tab, Priority.ALWAYS);

            tab.setOnAction(event ->
                    showCategory(category));

            bar.getChildren().add(tab);
        }

        ScrollPane scroll = new ScrollPane(menuItems);

        scroll.setFitToWidth(true);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        VBox.setVgrow(scroll, Priority.ALWAYS);

        menu.getChildren().addAll(bar, scroll);

        menu.setMinWidth(460);

        showCategory(0);

        return menu;
    }

    public void showCategory(int category) {

        tabs[category].setSelected(true);

        menuItems.getChildren().clear();

        if (category == 0 || category == 1) {
            showSignatures();
        }

        if (category == 0 || category == 2) {
            showPlatters();
        }

        if (category == 0 || category == 3) {
            showDrinks();
        }

        if (category == 0 || category == 4) {
            showSides();
        }
    }

    private HBox section(String name) {

        Label title = UiSupport.caption(name);

        title.getStyleClass().add("section-title");

        HBox row = new HBox(8);

        row.setFillHeight(false);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox block = new VBox(5, title, row);

        menuItems.getChildren().add(block);

        return row;
    }

    private void showSignatures() {

        HBox row = section("SIGNATURE PLATTERS");

        for (SignatureRecipe recipe : SignatureRecipe.values()) {

            Platter platter = recipe.createPlatter();

            Button button = menuButton(
                    recipe.getDisplayName(),
                    platter.getSize().getDisplayName()
                            + "  $" + platter.calculatePrice(pricing),
                    "signature",
                    recipe.name().toLowerCase(java.util.Locale.ROOT)
            );

            button.setOnAction(event ->
                    quickAdd(platter, 1));

            addTile(row, button);
        }
    }

    private void showPlatters() {

        HBox row = section("CUSTOM PLATTERS");

        for (PlatterType type : PlatterType.values()) {

            Button button = menuButton(
                    type.getDisplayName(),
                    "From $" + pricing.getBasePrice(Size.SMALL),
                    "platter",
                    ""
            );

            button.setOnAction(event ->
                    add(editor.platter(
                            new Platter(
                                    type,
                                    Size.MEDIUM,
                                    List.of(),
                                    Preparation.REGULAR
                            ), 1
                    ))
            );

            addTile(row, button);
        }
    }

    private void showDrinks() {

        HBox row = section("DRINKS");

        for (DrinkFlavor flavor : DrinkFlavor.values()) {

            Button button = menuButton(
                    flavor.getDisplayName(),
                    "Medium  $" + pricing.getDrinkPrice(Size.MEDIUM),
                    "drink",
                    flavor.name().toLowerCase(java.util.Locale.ROOT)
            );

            button.setOnAction(event ->
                    quickAdd(new Drink(flavor, Size.MEDIUM), 1));

            addTile(row, button);
        }
    }

    private void showSides() {

        HBox row = section("SIDES");

        for (SideType type : SideType.values()) {

            Button button = menuButton(
                    type.getDisplayName(),
                    "$" + pricing.getSidePrice(type),
                    "side",
                    type.name().toLowerCase(java.util.Locale.ROOT)
            );

            button.setOnAction(event ->
                    quickAdd(new Side(type), 1));

            addTile(row, button);
        }
    }

    private void addTile(HBox row, Button button) {

        HBox.setHgrow(button, Priority.ALWAYS);

        row.getChildren().add(button);
    }

    private Button menuButton(String name,
                              String detail,
                              String category,
                              String photo) {

        Label title = new Label(name);

        title.getStyleClass().add("tile-title");
        title.setWrapText(true);

        VBox content = new VBox(3);

        content.setAlignment(Pos.CENTER_LEFT);

        // Display a product photo if one is available
        URL image = photo.isEmpty()
                ? null
                : getClass().getResource(
                "/menu_photos/" + photo + ".png");

        if (image != null) {

            ImageView picture = new ImageView(
                    new Image(
                            image.toExternalForm(),
                            76,
                            22,
                            true,
                            true
                    )
            );

            content.getChildren().add(picture);
        }

        content.getChildren().addAll(
                title,
                UiSupport.caption(detail)
        );

        Button button = new Button();

        button.setGraphic(content);
        button.setAccessibleText(name + ", " + detail);

        button.setMinWidth(0);
        button.setPrefWidth(145);
        button.setMaxWidth(Double.MAX_VALUE);

        // Keep the menu tiles at a consistent height
        button.setMinHeight(92);
        button.setPrefHeight(92);
        button.setMaxHeight(92);

        content.maxWidthProperty().bind(
                javafx.beans.binding.Bindings.max(
                        0.0,
                        button.widthProperty().subtract(20)
                )
        );

        title.setMaxWidth(Double.MAX_VALUE);

        button.getStyleClass().addAll(
                "menu-tile",
                "tile-" + category
        );

        return button;
    }

    private VBox createCart() {

        Region space = new Region();

        HBox.setHgrow(space, Priority.ALWAYS);

        HBox header = new HBox(
                8,
                UiSupport.heading("Current order"),
                space,
                itemCount
        );

        header.setAlignment(Pos.CENTER_LEFT);

        cartScroll.setFitToWidth(true);

        cartScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        cartScroll.getStyleClass().add("cart-scroll");

        VBox.setVgrow(cartScroll, Priority.ALWAYS);

        Region totalSpace = new Region();

        HBox.setHgrow(totalSpace, Priority.ALWAYS);

        total.getStyleClass().add("total");

        HBox totals = new HBox(
                8,
                new Label("Order total"),
                totalSpace,
                total
        );

        totals.setAlignment(Pos.CENTER_LEFT);

        checkout.getStyleClass().add("primary");
        checkout.setMaxWidth(Double.MAX_VALUE);

        checkout.setOnAction(event -> checkout());

        cancel.getStyleClass().addAll(
                "danger", "cancel-order");

        cancel.setMaxWidth(Double.MAX_VALUE);

        cancel.setOnAction(event -> cancelOrder());

        VBox panel = new VBox(
                9,
                header,
                new Separator(),
                cartScroll,
                status,
                new Separator(),
                totals,
                checkout,
                cancel
        );

        panel.getStyleClass().addAll(
                "panel", "register-cart");

        panel.setPadding(new Insets(14));
        panel.setMinWidth(410);

        return panel;
    }

    private VBox cartRow(int index, OrderLine line) {

        MenuItem item = line.getItem();

        String[] parts =
                item.getDescription().split(" \\| ", 2);

        Label name = new Label(parts[0]);

        name.setWrapText(true);
        name.getStyleClass().add("line-name");

        Label amount = new Label(
                "$" + pricingService.calculateLineTotal(line));

        amount.getStyleClass().add("line-amount");

        Region space = new Region();

        HBox.setHgrow(space, Priority.ALWAYS);

        HBox heading = new HBox(
                6, name, space, amount);

        heading.setAlignment(Pos.TOP_LEFT);

        VBox row = new VBox(
                5,
                heading,
                UiSupport.caption(
                        "$" + item.calculatePrice(pricing) + " each")
        );

        if (parts.length > 1) {

            row.getChildren().add(
                    UiSupport.caption(parts[1]));
        }

        Button minus = action(
                "−", () -> adjust(index, -1));

        minus.setDisable(line.getQuantity() == 1);

        Button plus = action(
                "+", () -> adjust(index, 1));

        plus.setDisable(line.getQuantity() == 99);

        Button edit = action(
                "Edit", () -> edit(index));

        Button duplicate = action(
                "Copy", () -> duplicate(index));

        Button remove = action(
                "Remove", () -> remove(index));

        remove.getStyleClass().add("danger");

        Label qty = new Label(
                String.valueOf(line.getQuantity()));

        qty.getStyleClass().add("inline-qty");

        Region gap = new Region();

        HBox.setHgrow(gap, Priority.ALWAYS);

        HBox actions = new HBox(
                5,
                minus,
                qty,
                plus,
                gap,
                edit,
                duplicate,
                remove
        );

        actions.setAlignment(Pos.CENTER_LEFT);

        row.getChildren().add(actions);

        row.getStyleClass().add("cart-row");

        return row;
    }

    private Button action(String text, Runnable action) {

        Button button = new Button(text);

        button.getStyleClass().add("inline-action");

        button.setOnAction(event -> action.run());

        return button;
    }

    private void add(Optional<OrderLine> result) {

        result.ifPresent(line ->
                quickAdd(
                        line.getItem(),
                        line.getQuantity()
                ));
    }

    // Group only items with the same selections
    private boolean sameItem(MenuItem a, MenuItem b) {

        if (a.getClass() != b.getClass()) {
            return false;
        }

        if (a instanceof Platter first
                && b instanceof Platter second) {

            if (first.getType() != second.getType()
                    || first.getSize() != second.getSize()
                    || first.getPreparation() != second.getPreparation()
                    || first.getToppings().size()
                    != second.getToppings().size()) {

                return false;
            }

            for (Topping topping : first.getToppings()) {

                boolean found = false;

                for (Topping other : second.getToppings()) {

                    if (topping.getIngredient() == other.getIngredient()
                            && topping.isExtra() == other.isExtra()) {

                        found = true;
                    }
                }

                if (!found) {
                    return false;
                }
            }

            return true;
        }

        if (a instanceof Drink first
                && b instanceof Drink second) {

            return first.getFlavor() == second.getFlavor()
                    && first.getSize() == second.getSize();
        }

        if (a instanceof Side first
                && b instanceof Side second) {

            return first.getType() == second.getType();
        }

        return false;
    }

    private void quickAdd(MenuItem item, int quantity) {

        List<OrderLine> lines = order.getLines();

        int remaining = quantity;

        for (int i = 0;
             i < lines.size() && remaining > 0;
             i++) {

            OrderLine line = lines.get(i);

            if (sameItem(line.getItem(), item)) {

                int added = Math.min(
                        remaining,
                        99 - line.getQuantity());

                if (added > 0) {

                    order.changeQuantity(
                            i,
                            line.getQuantity() + added);
                }

                remaining -= added;
            }
        }

        if (remaining > 0) {

            order.addItem(item, remaining);
        }

        status.setText("Added " + item.getName());

        refresh();

        if (remaining > 0) {

            javafx.application.Platform.runLater(
                    () -> cartScroll.setVvalue(1));
        }
    }

    private void adjust(int index, int delta) {

        int quantity = order.getLines()
                .get(index).getQuantity() + delta;

        if (quantity >= 1 && quantity <= 99) {

            order.changeQuantity(index, quantity);

            status.setText("");

            refresh();
        }
    }

    private void edit(int index) {

        Optional<OrderLine> result =
                editor.edit(order.getLines().get(index));

        if (result.isPresent()) {

            OrderLine updated = result.get();

            order.replaceItem(
                    index, updated.getItem());

            order.changeQuantity(
                    index, updated.getQuantity());

            status.setText("Item updated");

            refresh();
        }
    }

    private void duplicate(int index) {

        OrderLine line = order.getLines().get(index);

        // Keep the copied item on a separate order line
        order.addItem(
                line.getItem(),
                line.getQuantity());

        status.setText("Item copied");

        refresh();

        javafx.application.Platform.runLater(
                () -> cartScroll.setVvalue(1));
    }

    private void remove(int index) {

        order.removeItem(index);

        status.setText("Item removed");

        refresh();
    }

    private void cancelOrder() {

        if (hasItems()
                && UiSupport.confirm(
                owner,
                "Cancel order",
                "Discard all current items?")) {

            order = new Order();

            status.setText("Order cancelled");

            refresh();
        }
    }

    public void checkout() {

        if (order.isEmpty()) {
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Checkout");
        dialog.setHeaderText("Review order");
        dialog.setResizable(true);

        ButtonType confirm = new ButtonType(
                "Confirm order",
                ButtonBar.ButtonData.OK_DONE);

        ButtonType back = new ButtonType(
                "Back to order",
                ButtonBar.ButtonData.CANCEL_CLOSE);

        DialogPane pane = dialog.getDialogPane();

        pane.setContent(createCheckoutSummary());
        pane.setPrefWidth(600);

        pane.getButtonTypes().addAll(confirm, back);

        pane.lookupButton(confirm)
                .getStyleClass().add("primary");

        dialog.setResultConverter(button -> button);

        UiSupport.style(dialog, owner);

        if (dialog.showAndWait().orElse(back) == confirm) {

            saveOrder();
        }
    }

    private VBox createCheckoutSummary() {

        Label quantityHeading = UiSupport.caption("QTY");

        quantityHeading.setMinWidth(42);

        Label itemHeading = UiSupport.caption("ITEM");

        HBox.setHgrow(itemHeading, Priority.ALWAYS);

        itemHeading.setMaxWidth(Double.MAX_VALUE);

        HBox headings = new HBox(
                10,
                quantityHeading,
                itemHeading,
                UiSupport.caption("AMOUNT")
        );

        headings.setPadding(new Insets(0, 8, 0, 8));

        VBox items = new VBox();

        for (OrderLine line : order.getLines()) {

            items.getChildren().add(
                    createCheckoutRow(line));
        }

        ScrollPane scroll = new ScrollPane(items);

        scroll.setFitToWidth(true);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        scroll.setPrefViewportHeight(300);
        scroll.setMinHeight(120);

        VBox.setVgrow(scroll, Priority.ALWAYS);

        Label count = UiSupport.caption(
                "Total items: " + order.getTotalQuantity());

        Label totalLabel = new Label("Order total");

        totalLabel.getStyleClass().add("line-name");

        // Calculate the total directly from the order
        Label amount = new Label(
                "$" + pricingService.calculateTotal(order));

        amount.getStyleClass().add("total");

        Region space = new Region();

        HBox.setHgrow(space, Priority.ALWAYS);

        HBox totals = new HBox(
                10,
                totalLabel,
                space,
                amount
        );

        totals.setAlignment(Pos.CENTER_LEFT);

        VBox footer = new VBox(5, count, totals);

        footer.setPadding(new Insets(4, 8, 0, 8));

        VBox summary = new VBox(
                10,
                headings,
                new Separator(),
                scroll,
                new Separator(),
                footer
        );

        summary.setPadding(new Insets(8));

        return summary;
    }

    private HBox createCheckoutRow(OrderLine line) {

        MenuItem item = line.getItem();

        Label quantity = new Label(
                String.valueOf(line.getQuantity()));

        quantity.getStyleClass().add("line-qty");
        quantity.setMinWidth(42);

        String[] description =
                item.getDescription().split(" \\| ", 2);

        Label name = new Label(description[0]);

        name.getStyleClass().add("line-name");
        name.setWrapText(true);

        VBox details = new VBox(
                4,
                name,
                UiSupport.caption(
                        "$" + item.calculatePrice(pricing) + " each")
        );

        if (description.length > 1) {

            details.getChildren().add(
                    UiSupport.caption(
                            description[1].replace(" | ", " · ")
                    ));
        }

        details.setMinWidth(0);
        details.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(details, Priority.ALWAYS);

        Label amount = new Label(
                "$" + pricingService.calculateLineTotal(line));

        amount.getStyleClass().add("line-amount");

        amount.setMinWidth(Region.USE_PREF_SIZE);

        HBox row = new HBox(
                10, quantity, details, amount);

        row.setAlignment(Pos.TOP_LEFT);

        row.getStyleClass().add("cart-row");

        row.setPadding(new Insets(10, 8, 10, 8));

        return row;
    }

    private void saveOrder() {

        File receipt;

        try {

            receipt = orderService.checkout(order);

        } catch (FileAlreadyExistsException e) {

            UiSupport.error(
                    owner,
                    "Receipt already exists",
                    "Order preserved. Try checkout again.");

            return;

        } catch (IOException e) {

            UiSupport.error(
                    owner,
                    "Could not save receipt",
                    "Order preserved.\n" + e.getMessage());

            return;
        }

        // Reset the order only after the receipt is saved
        String amount = total.getText();

        order = new Order();

        refresh();

        showCategory(0);

        status.setText(
                "Saved " + amount + " · " + receipt.getName());

        // Display the saved receipt
        receiptSaved.accept(receipt);
    }

    private void refresh() {

        cart.getChildren().clear();

        List<OrderLine> lines = order.getLines();

        for (int i = 0; i < lines.size(); i++) {

            cart.getChildren().add(
                    cartRow(i, lines.get(i)));
        }

        if (lines.isEmpty()) {

            cart.getChildren().add(
                    UiSupport.caption(
                            "Select an item to start an order."));
        }

        itemCount.setText(
                order.getTotalQuantity() + " items");

        total.setText(
                "$" + pricingService.calculateTotal(order));

        checkout.setText("Checkout · " + total.getText());

        checkout.setDisable(order.isEmpty());

        cancel.setDisable(order.isEmpty());
    }
}
