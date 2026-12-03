package com.company.controller;

import com.company.model.Vehicle;
import com.company.service.VehicleService;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class VehicleModalController {

    @FXML private Label lblError;
    @FXML private Label lblTitle;
    @FXML private ComboBox<String> cbAvailable;
    @FXML private TextField txtMileage;
    @FXML private TextField txtLicensePlate;
    @FXML private TextField txtModel;
    @FXML private TextField txtSeats;
    @FXML private TextField txtOfficeId;
    @FXML private ComboBox<String> cbTransmissionType;
    @FXML private ComboBox<String> cbFuelType;

    private Vehicle vehicle;
    private boolean editing;
    private boolean saved = false;
    private final VehicleService vehicleService = new VehicleService();

    @FXML
    public void initialize() {
        cbFuelType.getItems().setAll("Electric", "Hybrid", "Gasoline");
        cbAvailable.getItems().setAll(VehicleService.AVAILABLE, VehicleService.RESERVED, VehicleService.OUT_OF_SERVICE);
        cbTransmissionType.getItems().setAll("Manual", "Automatic");
    }

    /**
     * @param vehicle the vehicle to edit, or null to create a new one
     */
    public void setVehicle(Vehicle vehicle) {
        this.editing = vehicle != null;

        if (editing) {
            this.vehicle = vehicle;
            lblTitle.setText("Edit vehicle");
            txtLicensePlate.setText(vehicle.getLicensePlate());
            txtModel.setText(safe(vehicle.getModel()));
            txtMileage.setText(String.valueOf(vehicle.getKilometers()));
            txtSeats.setText(String.valueOf(vehicle.getSeats()));
            cbFuelType.setValue(vehicle.getFuelType());
            cbAvailable.setValue(vehicle.getAvailability());
            cbTransmissionType.setValue(vehicle.getTransmissionType());
            txtOfficeId.setText(String.valueOf(vehicle.getOfficeId()));

            txtLicensePlate.setDisable(true);
            txtModel.setDisable(true);
            txtSeats.setDisable(true);
            cbFuelType.setDisable(true);
            cbTransmissionType.setDisable(true);
        } else {
            // CREATE -- fields empty
            lblTitle.setText("New vehicle");
            this.vehicle = new Vehicle();
            cbAvailable.setValue(VehicleService.AVAILABLE);
        }
    }

    public Vehicle getVehicle() { return vehicle; }
    public boolean isSaved()   { return saved; }

    @FXML
    private void save() {
        int kilometers;
        int seats;
        long officeId;
        try {
            kilometers = Integer.parseInt(txtMileage.getText().trim());
            seats = Integer.parseInt(txtSeats.getText().trim());
            officeId = Long.parseLong(txtOfficeId.getText().trim());
        } catch (NumberFormatException e) {
            lblError.setText("Mileage, seats and office ID must be numeric.");
            return;
        }

        // Work on a copy: the object shown in the table is only replaced after a successful save
        Vehicle candidate = new Vehicle(
                txtLicensePlate.getText().trim(),
                txtModel.getText().trim(),
                kilometers,
                seats,
                cbFuelType.getValue(),
                cbAvailable.getValue(),
                cbTransmissionType.getValue(),
                officeId
        );

        String error = editing
                ? vehicleService.updateVehicle(candidate)
                : vehicleService.createVehicle(candidate);

        if (error != null) {
            lblError.setText(error);
        } else {
            vehicle = candidate;
            saved = true;
            closeWindow();
        }
    }

    @FXML
    private void cancel() {
        saved = false;
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) txtLicensePlate.getScene().getWindow();
        stage.close();
    }

    private String safe(String value) {
        return value != null ? value : "";
    }
}
