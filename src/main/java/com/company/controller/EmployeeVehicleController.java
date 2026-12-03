package com.company.controller;

import com.company.model.Reservation;
import com.company.model.Vehicle;
import com.company.service.ReservationService;
import com.company.util.Dialogs;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

public class EmployeeVehicleController {
    @FXML private TableView<Vehicle> tableVehicles;
    @FXML private TableColumn<Vehicle, String> colLicensePlate;
    @FXML private TableColumn<Vehicle, String> colModel;
    @FXML private TableColumn<Vehicle, Integer> colMileage;
    @FXML private TableColumn<Vehicle, Integer> colSeats;
    @FXML private TableColumn<Vehicle, String> colFuelType;
    @FXML private TableColumn<Vehicle, String> colTransmissionType;
    @FXML private TableColumn<Vehicle, Long> colOfficeId;
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;
    @FXML private TextField txtOffice;
    @FXML private Button btnReserve;
    @FXML private Label lblError;

    private final ReservationService reservationService = new ReservationService();
    private ArrayList<Vehicle> list = new ArrayList<>();

    @FXML
    public void initialize() {
        configureColumns();
        tableVehicles.setItems(FXCollections.observableArrayList());
        tableVehicles.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void configureColumns() {
        colLicensePlate.setCellValueFactory(new PropertyValueFactory<>("licensePlate"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colMileage.setCellValueFactory(new PropertyValueFactory<>("kilometers"));
        colSeats.setCellValueFactory(new PropertyValueFactory<>("seats"));
        colFuelType.setCellValueFactory(new PropertyValueFactory<>("fuelType"));
        colTransmissionType.setCellValueFactory(new PropertyValueFactory<>("transmissionType"));
        colOfficeId.setCellValueFactory(new PropertyValueFactory<>("officeId"));
    }

    @FXML
    void applyFilter() {
        LocalDate start = dpStartDate.getValue();
        LocalDate end = dpEndDate.getValue();
        String officeTxt = txtOffice.getText().trim();
        if (start == null || end == null || officeTxt.isEmpty()) {
            showAlert("You must provide the start date, the end date and the office.");
            return;
        }
        long officeFilter;
        try {
            officeFilter = Long.parseLong(officeTxt);
        } catch (NumberFormatException e) {
            showAlert("The Office ID must be a valid number.");
            return;
        }

        ArrayList<Vehicle> availables = new ArrayList<>();
        String message = reservationService.validateRangeDates(start, end);
        if (message == null) {
            lblError.setText("");
            availables = reservationService.getByDatesOffice(officeFilter, start, end);
        } else {
            lblError.setText(message);
        }

        list = availables;
        tableVehicles.setItems(FXCollections.observableArrayList(availables));
    }

    @FXML
    void clearFilter() {
        dpStartDate.setValue(null);
        dpEndDate.setValue(null);
        txtOffice.clear();
        list.clear();
        tableVehicles.setItems(FXCollections.observableArrayList());
    }

    @FXML
    void onReserve() {
        Vehicle vehicle = tableVehicles.getSelectionModel().getSelectedItem();
        if (vehicle == null) {
            showAlert("Select a vehicle.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Purpose of the reservation");
        dialog.setHeaderText("Enter the purpose of the reservation");
        dialog.setContentText("Purpose:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty() || result.get().trim().isEmpty()) {
            showAlert("You must provide a reason for the booking.");
            return;
        }

        String purpose = result.get().trim();

        // Confirmation
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm booking");
        confirmation.setHeaderText("Would you like to book this vehicle?");
        confirmation.setContentText("License plate: " + vehicle.getLicensePlate()
                + "\nModel: " + vehicle.getModel()
                + "\nStart date: "
                + dpStartDate.getValue()
                + "\nDate of completion: "
                + dpEndDate.getValue()
        );
        ButtonType accept = new ButtonType("Accept");
        ButtonType cancel = new ButtonType("Cancel");
        confirmation.getButtonTypes().setAll(accept, cancel);
        confirmation.showAndWait().ifPresent(response -> {
            if (response == accept) {
                Reservation reservation = new Reservation(
                        0,
                        vehicle.getLicensePlate(),
                        SessionManager.getInstance().getUser().getEmployeeId(),
                        dpStartDate.getValue(),
                        dpEndDate.getValue(),
                        0,
                        purpose,
                        "Pending"
                );
                String error = reservationService.createReservation(reservation);
                if (error == null) {
                    Dialogs.info("Reservation created successfully.");
                    applyFilter(); // the booked vehicle must disappear from the list
                } else {
                    showAlert(error);
                }
            }
        });
    }

    private void showAlert(String message) {
        Dialogs.warning(message);
    }
}

