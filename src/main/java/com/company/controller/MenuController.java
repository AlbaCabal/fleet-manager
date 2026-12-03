package com.company.controller;

import com.company.util.MoveScenes;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.io.IOException;

public class MenuController {

    @FXML private VBox contentArea;
    @FXML private HBox adminMenu;
    @FXML private HBox userMenu;
    @FXML private ToggleButton toggleMode;

    public VBox getContentArea() {
        return contentArea;
    }

    // Replaces the container’s content with that specified in the fxml
    public void loadWindow(String fxml) {
        try {
            // Get the root node
            Parent root = FXMLLoader.load(getClass().getResource("/com/company/" + fxml));
            loadWindow(root);
        } catch (IOException e) {
            System.err.println("Could not load " + fxml + ": " + e.getMessage());
        }
    }

    // Loads a root node into the specified container
    public void loadWindow(Parent root) {
        contentArea.getChildren().setAll(root);
        MoveScenes.applyCss(contentArea.getScene());
    }

    //XML files that correspond to each menu item with its respective FXML
    @FXML
    private HBox menuBar;

    // This method is always executed when the controller is loaded
    @FXML
    public void initialize() {
        menuBar.setVisible(false);
        menuBar.setManaged(false);

        if (adminMenu != null) {
            adminMenu.setVisible(false);
            adminMenu.setManaged(false);
        }

        if (userMenu != null) {
            userMenu.setVisible(true);
            userMenu.setManaged(true);
        }

        if (toggleMode != null) {
            toggleMode.setText("Switch to Admin");
        }
    }

    public void showMenu() {
        menuBar.setVisible(true);
        menuBar.setManaged(true);
    }

    public void goLogout() {
        loadWindow("logout.fxml");
    }

    public void changeBackground(Color c){
        String back = "-fx-background-color: #" + c.toString().substring(2, 8) + ";";
        contentArea.setStyle(back);
    }

    public void goProfile() {
        loadWindow("employee-user.fxml");
    }

    public void goVehicles() {
        loadWindow("vehicle-user.fxml");
    }

    public void goVehiclesAdmin() {
        loadWindow("vehicle-admin.fxml");
    }

    public void goReservations() {
        loadWindow("reservation-user.fxml");
    }

    public void goReservationsAdmin() {
        loadWindow("reservation-admin.fxml");
    }

    public void goNotifications() {
        loadWindow("notification-user.fxml");
    }

    public void goEmployees() {
        loadWindow("employee-admin.fxml");
    }

    public void goIncidents() {
        loadWindow("incident-admin.fxml");
    }

    @FXML
    private void changeMode() {
        if (adminMenu == null || userMenu == null || toggleMode == null) {
            return;
        }
        boolean adminActive = toggleMode.isSelected();

        adminMenu.setVisible(adminActive);
        adminMenu.setManaged(adminActive);

        userMenu.setVisible(!adminActive);
        userMenu.setManaged(!adminActive);

        toggleMode.setText(adminActive
                ? "Switch to User"
                : "Switch to Admin");
    }

    public void hideMenu() {
        menuBar.setVisible(false);
        menuBar.setManaged(false);
    }
}
