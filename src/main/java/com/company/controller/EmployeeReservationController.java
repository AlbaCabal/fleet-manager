package com.company.controller;

import com.company.model.Reservation;
import com.company.service.ReservationService;
import com.company.util.Dialogs;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.Optional;

public class EmployeeReservationController {

    @FXML private TableView<Reservation> tableReservations;
    @FXML private TableColumn<Reservation, Long> colId;
    @FXML private TableColumn<Reservation, String> colLicensePlate;
    @FXML private TableColumn<Reservation, String> colStartDate;
    @FXML private TableColumn<Reservation, String> colEndDate;
    @FXML private TableColumn<Reservation, Integer> colKilometers;
    @FXML private TableColumn<Reservation, String> colPurpose;
    @FXML private TableColumn<Reservation, String> colStatus;

    @FXML private ComboBox<String> cbFilter;
    @FXML private TextField txtSearch;

    private final ReservationService reservationService = new ReservationService();
    private ArrayList<Reservation> listReservations = new ArrayList<>();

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
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colKilometers.setCellValueFactory(new PropertyValueFactory<>("kilometersTraveled"));
        colPurpose.setCellValueFactory(new PropertyValueFactory<>("purpose"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void configureFilters() {
        cbFilter.setItems(FXCollections.observableArrayList("ID", "LicensePlate"));
        cbFilter.getSelectionModel().selectFirst();
    }

    private void loadTable() {
        long employeeId = SessionManager.getInstance().getUser().getEmployeeId();
        listReservations = reservationService.getReservationsByEmployeeId(employeeId);
        tableReservations.setItems(FXCollections.observableArrayList(listReservations));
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
        for (Reservation reservation : listReservations) {
            if ("ID".equals(filter)) {
                if (String.valueOf(reservation.getId()).contains(text)) {
                    filtered.add(reservation);
                }
            } else {
                if (reservation.getLicensePlate() != null && reservation.getLicensePlate().toLowerCase().contains(text.toLowerCase())) {
                    filtered.add(reservation);
                }
            }
        }
        tableReservations.setItems(FXCollections.observableArrayList(filtered)
        );
    }

    @FXML
    private void clearFilter() {
        txtSearch.clear();
        loadTable();
    }

    @FXML
    private void onEditKilometers() {
        Reservation reservation = tableReservations.getSelectionModel().getSelectedItem();
        if (reservation == null) {
            showAlert("Select a reservation.");
            return;
        }
        if (!reservation.getStatus().equalsIgnoreCase("Active") && !reservation.getStatus().equalsIgnoreCase("Pending")) {
            showAlert("Only active or pending bookings can be changed.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(String.valueOf(reservation.getKilometersTraveled()));
        dialog.setTitle("Update kilometers");
        dialog.setHeaderText("Enter the number of kilometers travelled");
        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return;
        }
        try {
            int kilometers = Integer.parseInt(result.get());
            reservation.setKilometersTraveled(kilometers);
            String response = reservationService.updateReservation(reservation);
            if (response == null) {
                loadTable();
                Dialogs.info("Kilometers updated correctly.");
            } else {
                showAlert(response);
            }

        } catch (NumberFormatException e) {
            showAlert("You must enter a valid number.");
        }
    }

    private void showAlert(String message) {
        Dialogs.warning(message);
    }
}
