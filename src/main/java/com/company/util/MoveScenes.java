package com.company.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Scene navigation helper for the primary stage.
 */
public class MoveScenes {

    private static Stage stage;

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    /**
     * Replaces the scene of the primary stage with the one defined in the given FXML,
     * keeping the maximized state of the window.
     * @param nameFXML FXML file name without the extension
     * @param title window title
     * @return the controller of the loaded view, or null if it could not be loaded
     */
    public static <T> T changeScene(String nameFXML, String title) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(MoveScenes.class.getResource("/com/company/" + nameFXML + ".fxml"));
            boolean wasMaximised = stage.isMaximized();
            Scene scene = new Scene(fxmlLoader.load(), 1400, 800);
            applyCss(scene);
            stage.setScene(scene);
            stage.setTitle(title);
            if (wasMaximised) {
                stage.setMaximized(true);
            }
            stage.show();
            return fxmlLoader.getController();
        } catch (IOException e) {
            System.err.println("Could not load " + nameFXML + ".fxml: " + e.getMessage());
            return null;
        }
    }

    /**
     * Adds the application stylesheet to a scene (once).
     */
    public static void applyCss(Scene scene) {
        URL cssUrl = MoveScenes.class.getResource("/com/company/css/app.css");
        if (cssUrl == null) {
            System.err.println("app.css was not found");
            return;
        }
        String css = cssUrl.toExternalForm();
        if (!scene.getStylesheets().contains(css)) {
            scene.getStylesheets().add(css);
        }
    }
}
