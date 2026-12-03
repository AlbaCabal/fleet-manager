package com.company.controller;

import com.company.model.Notification;
import com.company.service.NotificationService;
import com.company.util.Dialogs;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class NotificationController {
    @FXML private ListView<Notification> notificationList;
    @FXML private Button btnDelete;

    private final NotificationService notificationService = new NotificationService();
    private ArrayList<Notification> list;

    @FXML
    public void initialize() {
        loadNotifications();
        notificationList.setCellFactory(param ->
                new ListCell<>() {
                    @Override
                    protected void updateItem(Notification n, boolean empty) {
                        super.updateItem(n, empty);
                        if (empty || n == null) {
                            setGraphic(null);
                            return;
                        }

                        Label message = new Label(n.getComment());
                        message.setWrapText(true);
                        message.setStyle("-fx-font-size: 20px;" + "-fx-text-fill: #4a5568;");

                        Label date = new Label(n.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                        date.setStyle("-fx-text-fill: #666666;");
                        Region space = new Region();
                        HBox.setHgrow(space, Priority.ALWAYS);
                        HBox header = new HBox(15, message, space, date);
                        VBox container = new VBox(header);
                        container.setPadding(new javafx.geometry.Insets(10));
                        if (n.isRead()) {
                            container.setStyle(
                                    "-fx-background-color:#e9eef5;" +
                                            "-fx-background-radius:8;" +
                                            "-fx-text-fill: #4a5568;"
                            );
                        } else {
                            container.setStyle(
                                    "-fx-background-color:white;" +
                                            "-fx-background-radius:8;" +
                                            "-fx-border-color:#d9d9d9;" +
                                            "-fx-border-radius:8;" +
                                            "-fx-text-fill: #4a5568;"
                            );
                        }
                        setGraphic(container);
                    }
                });
        notificationList.setOnMouseClicked(event -> {
            Notification selected = notificationList.getSelectionModel().getSelectedItem();
            if (selected == null) {
                return;
            }
            if (!selected.isRead()) {
                notificationService.markAsRead(selected.getId());
                selected.setRead(true);
                notificationList.refresh();
            }
        });
    }

    private void loadNotifications() {
        long employeeId = SessionManager.getInstance().getUser().getEmployeeId();
        list = notificationService.getByEmployeeId(employeeId);
        notificationList.setItems(FXCollections.observableArrayList(list));
        notificationList.refresh();
    }

    @FXML
    private void onDelete() {
        Notification selectedItem = notificationList.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert("Select a notification.");
            return;
        }
        if (Dialogs.confirm("Delete notification?")) {
            notificationService.deleteNotification(selectedItem.getId());
            loadNotifications();
        }
    }

    private void showAlert(String message) {
        Dialogs.warning(message);
    }
}
