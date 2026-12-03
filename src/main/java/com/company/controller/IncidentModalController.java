package com.company.controller;

import com.company.model.Incident;
import com.company.service.IncidentService;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class IncidentModalController {

    @FXML private Label lblTitle;
    @FXML private TextField txtDescription;
    @FXML private DatePicker dpEndDate;
    @FXML private DatePicker dpExpectedEndDate;
    @FXML private DatePicker dpStartDate;
    @FXML private TextField txtId;
    @FXML private TextField txtLicensePlate;
    @FXML private TextField txtPrice;
    @FXML private ComboBox<String> cbType;

    @FXML private Label lblError;

    private Incident incident;
    private boolean editing;
    private boolean saved = false;
    private final IncidentService incidentService = new IncidentService();

    @FXML
    public void initialize() {
        cbType.getItems().setAll("Breakdown", "Maintenance", "Other");
    }

    /**
     * @param incident the incident to edit, or null to create a new one
     */
    public void setIncident(Incident incident) {
        this.editing = incident != null;

        if (editing) {
            this.incident = incident;
            lblTitle.setText("Edit incident");
            txtId.setText(String.valueOf(incident.getId()));
            txtLicensePlate.setText(incident.getVehicleLicensePlate());
            cbType.setValue(incident.getType());
            txtPrice.setText(incident.getCost() != null ? incident.getCost().toString() : "");
            txtDescription.setText(incident.getDescription());
            dpStartDate.setValue(incident.getStartDate());
            dpEndDate.setValue(incident.getEndDate());
            dpExpectedEndDate.setValue(incident.getExpectedEndDate());

            txtId.setDisable(true);
            txtLicensePlate.setDisable(true);
            cbType.setDisable(true);
            dpStartDate.setDisable(true);
            dpExpectedEndDate.setDisable(true);
        } else {
            lblTitle.setText("New incident");
            this.incident = new Incident();
            txtId.setDisable(true);
        }
    }

    public Incident getIncident() {
        return incident;
    }

    public boolean isSaved() {
        return saved;
    }

    @FXML
    private void save() {
        if (txtLicensePlate.getText().isBlank()
                || cbType.getValue() == null
                || txtPrice.getText().isBlank()
                || txtDescription.getText().isBlank()
                || dpStartDate.getValue() == null
                || dpExpectedEndDate.getValue() == null) {

            lblError.setText("Fill in all required fields.");
            return;
        }

        BigDecimal cost;
        try {
            cost = new BigDecimal(txtPrice.getText().trim());
        } catch (NumberFormatException e) {
            lblError.setText("The price must be a valid number.");
            return;
        }

        // Work on a copy: the object shown in the table is only replaced after a successful save
        Incident candidate = new Incident(
                editing ? incident.getId() : 0,
                txtLicensePlate.getText().trim(),
                cbType.getValue(),
                cost,
                txtDescription.getText().trim(),
                dpStartDate.getValue(),
                dpEndDate.getValue(),
                dpExpectedEndDate.getValue()
        );

        String error = editing
                ? incidentService.updateIncident(candidate)
                : incidentService.createIncident(candidate);

        if (error != null) {
            lblError.setText(error);
        } else {
            incident = candidate;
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
        Stage stage = (Stage) txtId.getScene().getWindow();
        stage.close();
    }
}
