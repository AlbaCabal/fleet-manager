package com.company.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class LogoutController {
    @FXML
    Label welcomeText;

    @FXML
    public void initialize() {
        if (SessionManager.getInstance().isLogged()) {
            welcomeText.setText("User " + SessionManager.getInstance().getUser().getUsername() + " logged out");
        }
    }
    @FXML
    public void onLoginButtonClick() {
        SessionManager.getInstance().logout();
        MenuController menu = SessionManager.getInstance().getMenuController();
        menu.hideMenu();
        SessionManager.getInstance().getMenuController().loadWindow("login.fxml");
    }
}
