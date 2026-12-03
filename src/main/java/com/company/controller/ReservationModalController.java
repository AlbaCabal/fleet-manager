package com.company.controller;

import com.company.model.Reservation;
import com.company.service.ReservationService;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Edit dialog for an existing reservation (reservations are created by employees from the
 * "Reserve vehicle" screen, so there is no "new reservation" mode here).
 */
public class ReservationModalController {

    @FXML private Label lblTitle;

    @FXML private TextField txtId;
    @FXML private TextField txtLicensePlate;
    @FXML private TextField txtEmployeeId;
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;
    @FXML private TextField txtKilometers;
    @FXML private TextField txtPurpose;
    @FXML private ComboBox<String> cbStatus;

    @FXML private Label lblError;

    private Reservation reservation;
    private boolean saved = false;
    private final ReservationService reservationService = new ReservationService();

    @FXML
    public void initialize() {
        cbStatus.getItems().setAll("Pending", "Active", "Completed", "Cancelled");
    }

    /**
     * @param reservation the reservation to edit (must not be null)
     */
    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
        lblTitle.setText("Edit reservation");
        txtId.setText(String.valueOf(reservation.getId()));
        txtLicensePlate.setText(reservation.getLicensePlate());
        txtEmployeeId.setText(String.valueOf(reservation.getEmployeeId()));
        dpStartDate.setValue(reservation.getStartDate());
        dpEndDate.setValue(reservation.getEndDate());
        txtKilometers.setText(String.valueOf(reservation.getKilometersTraveled()));
        txtPurpose.setText(reservation.getPurpose() != null ? reservation.getPurpose() : "");
        cbStatus.setValue(reservation.getStatus());

        txtId.setDisable(true);
        txtLicensePlate.setDisable(true);
        txtEmployeeId.setDisable(true);
        dpStartDate.setDisable(true);
        dpEndDate.setDisable(true);
    }

    @FXML
    private void save() {
        int kilometers;
        try {
            kilometers = Integer.parseInt(txtKilometers.getText().trim());
        } catch (NumberFormatException e) {
            lblError.setText("The kilometres must be a valid number.");
            return;
        }

        // Work on a copy: the object shown in the table is only replaced after a successful save
        Reservation candidate = new Reservation(
                reservation.getId(),
                reservation.getLicensePlate(),
                reservation.getEmployeeId(),
                dpStartDate.getValue(),
                dpEndDate.getValue(),
                kilometers,
                txtPurpose.getText().trim(),
                cbStatus.getValue()
        );

        String error = reservationService.updateReservation(candidate);
        if (error != null) {
            lblError.setText(error);
            return;
        }
        reservation = candidate;
        saved = true;
        close();
    }

    @FXML
    private void cancel() {
        saved = false;
        close();
    }

    private void close() {
        Stage stage = (Stage) txtLicensePlate.getScene().getWindow();
        stage.close();
    }

    public Reservation getReservation() {
        return reservation;
    }

    public boolean isSaved() {
        return saved;
    }
}
