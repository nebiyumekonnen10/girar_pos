
package com.pluralsight.ui.gui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.stage.Window;

final class UiSupport {

    private UiSupport() {
    }

    static Label heading(String text) {

        Label label = new Label(text);
        label.getStyleClass().add("heading");

        return label;
    }

    static Label caption(String text) {

        Label label = new Label(text);
        label.getStyleClass().add("caption");
        label.setWrapText(true);

        return label;
    }

    // Apply the application stylesheet to dialogs
    static void style(Dialog<?> dialog, Window owner) {

        dialog.initOwner(owner);

        dialog.getDialogPane().getStylesheets().addAll(
                owner.getScene().getStylesheets());
    }

    static boolean confirm(Window owner,
                           String title, String message) {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                message,
                ButtonType.OK,
                ButtonType.CANCEL);

        alert.setTitle(title);
        alert.setHeaderText(title);

        style(alert, owner);

        return alert.showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    static void info(Window owner,
                     String title, String message) {

        message(owner,
                Alert.AlertType.INFORMATION,
                title, message);
    }

    static void error(Window owner,
                      String title, String message) {

        message(owner,
                Alert.AlertType.ERROR,
                title, message);
    }

    private static void message(Window owner,
                                Alert.AlertType type,
                                String title,
                                String message) {

        Alert alert = new Alert(
                type, message, ButtonType.OK);

        alert.setTitle(title);
        alert.setHeaderText(title);

        style(alert, owner);

        alert.showAndWait();
    }
}
