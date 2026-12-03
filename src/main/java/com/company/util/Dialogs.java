package com.company.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * Small helpers for the simple dialogs used across the controllers.
 */
public final class Dialogs {

    private Dialogs() {
    }

    public static void warning(String message) {
        show(Alert.AlertType.WARNING, message);
    }

    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, message);
    }

    /**
     * Asks the user to confirm an action.
     * @return true if the user pressed OK
     */
    public static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    private static void show(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
