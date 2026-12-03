package com.company;

import com.company.controller.MenuController;
import com.company.controller.SessionManager;
import com.company.util.MoveScenes;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AppFX extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        MoveScenes.init(stage);

        FXMLLoader menuLoader = new FXMLLoader(getClass().getResource("/com/company/menu-admin.fxml"));
        Scene scene = new Scene(menuLoader.load(), 1400, 800);

        MoveScenes.applyCss(scene);

        MenuController menuController = menuLoader.getController();
        SessionManager.getInstance().setMenuController(menuController);

        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/com/company/login.fxml"));
        Parent loginRoot = loginLoader.load();
        menuController.loadWindow(loginRoot);

        stage.setScene(scene);
        stage.setTitle("Login");
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}