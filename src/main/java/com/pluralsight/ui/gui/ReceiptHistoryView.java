package com.pluralsight.ui.gui;

import com.pluralsight.data.ReceiptFileManager;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Window;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ReceiptHistoryView extends BorderPane {

    private final Window owner;
    private final ReceiptFileManager files;
    private final TextField search = new TextField();
    private final ListView<File> receipts = new ListView<>();
    private final VBox paper = createPaper();
    private final ScrollPane preview = createPreview(paper);
    private final Label status = UiSupport.caption("");
    private final Button print = new Button("Print receipt");
    private final Button open = new Button("Open original file");

    public ReceiptHistoryView(Window owner, ReceiptFileManager files) {
        this.owner = owner;
        this.files = files;
        setPadding(new Insets(16));
        setTop(createSearchBar());
        setCenter(createReceiptPanels());
        displayReceipt(null);
    }

    private VBox createSearchBar() {
        search.setPromptText("Search by date, filename, item or amount");
        HBox.setHgrow(search, Priority.ALWAYS);
        Button find = new Button("Search");
        find.getStyleClass().add("primary");
        Button all = new Button("View all");
        find.setOnAction(event -> loadReceipts());
        search.setOnAction(event -> loadReceipts());
        all.setOnAction(event -> refresh());
        HBox actions = new HBox(8, search, find, all);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox header = new VBox(10, UiSupport.heading("Receipt history"), actions, status);
        header.setPadding(new Insets(4, 4, 12, 4));
        return header;
    }

    private SplitPane createReceiptPanels() {
        receipts.setMinWidth(235);
        receipts.setPlaceholder(UiSupport.caption("No receipts found."));
        receipts.setCellFactory(list -> new ListCell<File>() {
            @Override
            protected void updateItem(File file, boolean empty) {
                super.updateItem(file, empty);
                setText(empty || file == null ? null : file.getName());
            }
        });
        receipts.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldFile, newFile) -> displayReceipt(newFile));
        VBox left = new VBox(10, UiSupport.heading("Saved receipts"), receipts);
        left.getStyleClass().add("panel");
        left.setPadding(new Insets(12));
        VBox.setVgrow(receipts, Priority.ALWAYS);

        VBox.setVgrow(preview, Priority.ALWAYS);
        print.getStyleClass().add("primary");
        print.setOnAction(event -> printReceipt(receipts.getSelectionModel().getSelectedItem(), owner));
        open.setOnAction(event -> openReceipt());
        HBox actions = new HBox(8, print, open);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox right = new VBox(10, UiSupport.heading("Receipt preview"), preview, actions);
        right.getStyleClass().add("panel");
        right.setPadding(new Insets(12));
        right.setMinWidth(350);
        SplitPane split = new SplitPane(left, right);
        split.setDividerPositions(0.30);
        return split;
    }

    private VBox createPaper() {
        VBox sheet = new VBox(10);
        sheet.setPadding(new Insets(24));
        sheet.setMaxWidth(420);
        sheet.setMinWidth(0);
        sheet.setMaxHeight(Region.USE_PREF_SIZE);
        sheet.setStyle("-fx-background-color: white;" +
                "-fx-border-color: #d5d0c7;-fx-border-width: 1;");
        return sheet;
    }

    private ScrollPane createPreview(VBox sheet) {
        StackPane container = new StackPane(sheet);
        container.setAlignment(Pos.TOP_CENTER);
        container.setPadding(new Insets(24));
        ScrollPane scroll = new ScrollPane(container);
        scroll.setFitToWidth(true);
        scroll.setPannable(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #eae7e0;-fx-background-color: #eae7e0;");
        return scroll;
    }

    public void refresh() {
        search.clear();
        loadReceipts();
    }

    private void loadReceipts() {
        receipts.getSelectionModel().clearSelection();
        receipts.getItems().clear();
        displayReceipt(null);
        try {
            String keyword = search.getText().trim();
            List<File> results = keyword.isEmpty()
                    ? files.listReceipts() : files.searchReceipts(keyword);
            receipts.getItems().setAll(results);
            status.setText(results.size() + " receipt(s) found");
            if (!results.isEmpty()) {
                receipts.getSelectionModel().selectFirst();
            }
        } catch (IOException e) {
            status.setText("Could not read receipts.");
            UiSupport.error(owner, "Receipt history", e.getMessage());
        }
    }

    private void displayReceipt(File file) {
        boolean loaded = renderReceipt(paper, file);
        preview.setVvalue(0);
        print.setDisable(!loaded);
        open.setDisable(!loaded);
    }

    // Show the saved receipt after checkout.
    public void showCompletedReceipt(File file) {
        VBox sheet = createPaper();
        boolean loaded = renderReceipt(sheet, file);
        ScrollPane scroll = createPreview(sheet);
        scroll.setPrefViewportHeight(470);
        scroll.setMinHeight(160);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Receipt");
        dialog.setHeaderText(loaded ? "Order saved" : "Order saved — preview unavailable");
        dialog.setResizable(true);
        ButtonType printButton = new ButtonType("Print receipt", ButtonBar.ButtonData.OTHER);
        ButtonType nextOrder = new ButtonType("New order", ButtonBar.ButtonData.CANCEL_CLOSE);
        DialogPane pane = dialog.getDialogPane();
        pane.setPrefWidth(550);
        pane.setContent(scroll);
        pane.getButtonTypes().addAll(printButton, nextOrder);
        Button newOrder = (Button) pane.lookupButton(nextOrder);
        newOrder.getStyleClass().add("primary");
        newOrder.setDefaultButton(true);
        pane.lookupButton(printButton).setDisable(!loaded);
        pane.lookupButton(printButton).addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            printReceipt(file, pane.getScene().getWindow());
        });
        UiSupport.style(dialog, owner);
        dialog.showAndWait();
    }

    // Both receipt screens read the original saved file.
    private boolean renderReceipt(VBox sheet, File file) {
        sheet.getChildren().clear();
        if (file == null) {
            showMessage(sheet, "Select a receipt.");
            return false;
        }
        try {
            String savedText = files.readReceipt(file);
            if (!showFormattedReceipt(sheet, file, savedText)) {
                showOriginalReceipt(sheet, savedText);
            }
            return true;
        } catch (IOException e) {
            showMessage(sheet, "Could not read this receipt.\n" + e.getMessage());
            return false;
        }
    }

    private boolean showFormattedReceipt(VBox sheet, File file, String savedText) {
        List<String> lines = new ArrayList<>();
        for (String line : savedText.split("\\R")) {
            line = line.trim();
            if (!line.isEmpty() && !line.matches("[=-]+")) {
                lines.add(line);
            }
        }
        if (lines.size() < 11) return false;

        int footerIndex = lines.lastIndexOf("Thank you for visiting Girar!");
        int totalIndex = footerIndex - 2;
        if (totalIndex < 7 || footerIndex + 1 >= lines.size()) return false;

        List<String> footer = lines.subList(footerIndex, lines.size());
        List<String> oldFooter = List.of("Thank you for visiting Girar!", "www.girars.com");
        List<String> newFooter = List.of("Thank you for visiting Girar!",
                "9911 Aurora Ave N", "Seattle, WA 98103", "(206) 702-0655", "www.girars.com");
        if (!footer.equals(oldFooter) && !footer.equals(newFooter)) return false;

        if (!lines.get(0).equals("GIRAR POS")
                || !lines.get(1).equals("ORDER RECEIPT")
                || !lines.get(2).startsWith("Date:")
                || !lines.get(totalIndex).startsWith("Total Items:")
                || !lines.get(totalIndex + 1).startsWith("Order Total:")
                || (totalIndex - 3) % 4 != 0) return false;

        for (int i = 3; i < totalIndex; i += 4) {
            if (!lines.get(i + 1).startsWith("Quantity:")
                    || !lines.get(i + 2).startsWith("Unit Price:")
                    || !lines.get(i + 3).startsWith("Subtotal:")) return false;
        }

        sheet.getChildren().addAll(createReceiptHeader(file, getValue(lines.get(2))),
                new Separator(), createReceiptRow("ITEM", "AMOUNT", 11, true));
        for (int i = 3; i < totalIndex; i += 4) {
            sheet.getChildren().add(createReceiptItem(lines.get(i),
                    getValue(lines.get(i + 1)), getValue(lines.get(i + 2)),
                    getValue(lines.get(i + 3))));
        }
        sheet.getChildren().addAll(new Separator(),
                createReceiptRow("Total items", getValue(lines.get(totalIndex)), 13, false),
                createReceiptRow("TOTAL", getValue(lines.get(totalIndex + 1)), 22, true),
                new Separator(), createReceiptFooter());
        return true;
    }

    private VBox createReceiptHeader(File file, String date) {
        VBox header = new VBox(5);
        header.setAlignment(Pos.CENTER);
        URL logo = getClass().getResource("/girar-round-logo.png");
        if (logo != null) {
            ImageView mark = new ImageView(new Image(logo.toExternalForm()));
            mark.setFitWidth(85);
            mark.setFitHeight(85);
            mark.setPreserveRatio(true);
            mark.setSmooth(true);
            header.getChildren().add(mark);
        }
        Label restaurant = receiptLabel("Girar Bar & Restaurant", 17, true);
        Label title = receiptLabel("ORDER RECEIPT", 12, true);
        Label timestamp = receiptLabel(date, 12, false);
        Label number = receiptLabel("Receipt #" + file.getName().replace(".txt", ""), 11, false);
        header.getChildren().addAll(restaurant, title, timestamp, number);
        header.setPadding(new Insets(0, 0, 8, 0));
        return header;
    }

    private VBox createReceiptItem(String description, String quantity,
                                   String unitPrice, String subtotal) {
        String[] parts = description.split(" \\| ");
        VBox item = new VBox(5, createReceiptRow(quantity + " × " + parts[0], subtotal, 14, true),
                receiptLabel(unitPrice + " each", 12, false));
        if (parts.length > 1) {
            item.getChildren().add(receiptLabel("Preparation: " + parts[1], 12, false));
        }
        if (parts.length > 2) {
            StringBuilder ingredients = new StringBuilder();
            for (int i = 2; i < parts.length; i++) {
                if (ingredients.length() > 0) ingredients.append(", ");
                ingredients.append(parts[i]);
            }
            Label details = receiptLabel(ingredients.toString(), 12, false);
            details.setWrapText(true);
            item.getChildren().add(details);
        }
        item.setPadding(new Insets(6, 0, 8, 0));
        return item;
    }

    private HBox createReceiptRow(String name, String value, int fontSize, boolean bold) {
        Label left = receiptLabel(name, fontSize, bold);
        Label right = receiptLabel(value, fontSize, bold);
        left.setWrapText(true);
        left.setMinWidth(0);
        left.setMaxWidth(Double.MAX_VALUE);
        right.setMinWidth(Region.USE_PREF_SIZE);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox row = new HBox(10, left, right);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private VBox createReceiptFooter() {
        VBox footer = new VBox(4,
                receiptLabel("Thank you for visiting Girar!", 12, true),
                receiptLabel("9911 Aurora Ave N", 12, false),
                receiptLabel("Seattle, WA 98103", 12, false),
                receiptLabel("(206) 702-0655", 12, false),
                receiptLabel("www.girars.com", 12, false));
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(8, 0, 0, 0));
        return footer;
    }

    private Label receiptLabel(String text, int fontSize, boolean bold) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: " + fontSize + "px;" +
                "-fx-text-fill: #222222;-fx-font-weight: " + (bold ? "bold" : "normal") + ";");
        return label;
    }

    private String getValue(String line) {
        return line.substring(line.indexOf(':') + 1).trim();
    }

    private void showMessage(VBox sheet, String message) {
        Label label = receiptLabel(message, 13, false);
        label.setWrapText(true);
        sheet.getChildren().add(label);
    }

    private void showOriginalReceipt(VBox sheet, String savedText) {
        TextArea original = new TextArea(savedText);
        original.setEditable(false);
        original.setWrapText(true);
        original.setPrefRowCount(20);
        original.getStyleClass().add("receipt-text");
        sheet.getChildren().add(original);
    }

    private void printReceipt(File file, Window dialogOwner) {
        if (file == null || !UiSupport.confirm(dialogOwner, "Print receipt",
                "Send " + file.getName() + " to the system printing application?")) return;
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.PRINT)) {
                Desktop.getDesktop().print(file);
                UiSupport.info(dialogOwner, "Print request", "Receipt sent to the printing application.");
            } else {
                manualPrint(file, dialogOwner);
            }
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
            manualPrint(file, dialogOwner);
        }
    }

    private void openReceipt() {
        File file = receipts.getSelectionModel().getSelectedItem();
        if (file == null) return;
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
            } else {
                manualPrint(file, owner);
            }
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
            manualPrint(file, owner);
        }
    }

    private void manualPrint(File file, Window dialogOwner) {
        UiSupport.info(dialogOwner, "Open or print manually",
                "Use your text editor or printing application to open:\n" + file.getAbsolutePath());
    }
}
