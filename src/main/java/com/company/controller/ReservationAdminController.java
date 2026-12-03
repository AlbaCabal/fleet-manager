package com.company.controller;

import com.company.model.Reservation;
import com.company.util.Dialogs;
import com.company.service.ReservationService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;

public class ReservationAdminController {

    @FXML private TableView<Reservation> tableReservations;
    @FXML private TableColumn<Reservation, Long> colId;
    @FXML private TableColumn<Reservation, String> colLicensePlate;
    @FXML private TableColumn<Reservation, Long> colEmployeeId;
    @FXML private TableColumn<Reservation, LocalDate> colStartDate;
    @FXML private TableColumn<Reservation, LocalDate> colEndDate;
    @FXML private TableColumn<Reservation, Integer> colKilometers;
    @FXML private TableColumn<Reservation, String> colPurpose;
    @FXML private TableColumn<Reservation, String> colStatus;
    @FXML private ComboBox<String> cbFilter;
    @FXML private TextField txtSearch;

    private final ReservationService reservationService = new ReservationService();
    private ArrayList<Reservation> listComplete = new ArrayList<>();

    @FXML
    public void initialize() {
        configureColumns();
        configureFilters();
        loadTable();
        tableReservations.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void configureColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colLicensePlate.setCellValueFactory(new PropertyValueFactory<>("licensePlate"));
        colEmployeeId.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colKilometers.setCellValueFactory(new PropertyValueFactory<>("kilometersTraveled"));
        colPurpose.setCellValueFactory(new PropertyValueFactory<>("purpose"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void configureFilters() {
        cbFilter.setItems(FXCollections.observableArrayList(
                "ID",
                "License plate",
                "Employee",
                "Status"
        ));
        cbFilter.getSelectionModel().selectFirst();
    }

    private void loadTable() {
        listComplete = reservationService.getAll();
        tableReservations.setItems(FXCollections.observableArrayList(listComplete));
        tableReservations.refresh();
    }

    @FXML
    private void applyFilter() {
        String filter = cbFilter.getValue();
        String text = txtSearch.getText().trim();
        if (text.isEmpty()) {
            loadTable();
            return;
        }
        ArrayList<Reservation> filtered = new ArrayList<>();
        for (Reservation reservation : listComplete) {
            switch (filter) {
                case "ID":
                    try {
                        long id = Long.parseLong(text);
                        if (reservation.getId() == id) {
                            filtered.add(reservation);
                        }
                    } catch (Exception ignored) { }
                    break;
                case "License plate":
                    if (reservation.getLicensePlate().toLowerCase().contains(text.toLowerCase())) {
                        filtered.add(reservation);
                    }
                    break;
                case "Employee":
                    try {
                        long employee = Long.parseLong(text);
                        if (reservation.getEmployeeId() == employee) {
                            filtered.add(reservation);
                        }
                    } catch (Exception ignored) { }
                    break;
                case "Status":
                    if (reservation.getStatus().toLowerCase().contains(text.toLowerCase())) {
                        filtered.add(reservation);
                    }
                    break;
            }
        }
        tableReservations.setItems(FXCollections.observableArrayList(filtered)
        );
    }

    @FXML
    private void clearFilter() {
        txtSearch.clear();
        cbFilter.getSelectionModel().selectFirst();
        loadTable();
    }

    @FXML
    private void onEdit() {
        Reservation selected = tableReservations.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a reservation to edit.");
            return;
        }
        try {
            ReservationModalController ctrl = openModal("Edit reservation", selected);

            if (ctrl.isSaved()) {
                // The modal itself has already called `reservationService.updateReservation(...)`
                loadTable();
            }
        } catch (Exception e) {
            showAlert("The dialog could not be opened: " + e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Reservation selected = tableReservations.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a reservation.");
            return;
        }
        if (!Dialogs.confirm("Do you want to delete the reservation " + selected.getId() + "?")) {
            return;
        }
        String error = reservationService.deleteReservation(selected.getId());
        if (error != null) {
            showAlert(error);
        }
        loadTable();
    }

    // Helper: opens the modal’s FXML and returns its controller
    private ReservationModalController openModal(String title, Reservation reservation) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/company/modal-reservation.fxml"));
        Parent root = loader.load();
        ReservationModalController ctrl = loader.getController();
        ctrl.setReservation(reservation);

        Scene modalScene = new Scene(root);

        URL cssUrl = getClass().getResource("/com/company/css/app.css");
        if (cssUrl != null) {
            modalScene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage modalStage = new Stage();
        modalStage.setTitle(title);
        modalStage.setScene(modalScene);
        modalStage.initModality(Modality.APPLICATION_MODAL);

        modalStage.initOwner(tableReservations.getScene().getWindow());
        modalStage.showAndWait();

        return ctrl;
    }

    private void showAlert(String message) {
        Dialogs.warning(message);
    }
}
