package com.company.controller;

import com.company.model.Incident;
import com.company.util.Dialogs;
import com.company.service.IncidentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class IncidentAdminController {
    @FXML private TableColumn<Incident, String> colDescription;
    @FXML private TableColumn<Incident, String> colExpectedEndDate;
    @FXML private TableColumn<Incident, String> colEndDate;
    @FXML private TableColumn<Incident, String> colStartDate;
    @FXML private TableColumn<Incident, Integer> colId;
    @FXML private TableColumn<Incident, String> colLicensePlate;
    @FXML private TableColumn<Incident, BigDecimal> colPrice;
    @FXML private TableColumn<Incident, String> colType;
    @FXML private TableView<Incident> tableIncidents;

    @FXML private Button btnCreate;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;

    @FXML private ComboBox<String> cbFilter;
    @FXML private TextField txtSearch;

    private final IncidentService incidentService = new IncidentService();
    private ArrayList<Incident> list = new ArrayList<>();

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public IncidentAdminController() {}

    @FXML
    public void initialize() {
        configureColumns();
        configureOpcFilter();
        loadTable();
        tableIncidents.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadTable() {
        list = incidentService.getAll();

        tableIncidents.setItems(FXCollections.observableArrayList(list));
        tableIncidents.refresh();
    }

    private void configureOpcFilter() {
        cbFilter.setItems(FXCollections.observableArrayList("LicensePlate", "Id"));
        cbFilter.getSelectionModel().selectFirst();
    }

    private void configureColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colLicensePlate.setCellValueFactory(new PropertyValueFactory<>("vehicleLicensePlate"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("cost"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colStartDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStartDate() != null
                        ? data.getValue().getStartDate().format(DTF) : "---"));
        colExpectedEndDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getExpectedEndDate() != null
                        ? data.getValue().getExpectedEndDate().format(DTF) : "---"));
        colEndDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEndDate() != null
                        ? data.getValue().getEndDate().format(DTF) : "---"));
    }

    @FXML
    void applyFilter() {
        String option = cbFilter.getValue();
        String text  = txtSearch.getText().trim();

        if (text.isEmpty()) {
            tableIncidents.setItems(FXCollections.observableArrayList(list));
            return;
        }

        // Filter the already loaded list, so a vehicle with several incidents shows all of them
        ArrayList<Incident> filtered = new ArrayList<>();
        if ("LicensePlate".equals(option)) {
            for (Incident incident : list) {
                if (incident.getVehicleLicensePlate().toLowerCase().contains(text.toLowerCase())) {
                    filtered.add(incident);
                }
            }
        } else {
            int id;
            try {
                id = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                showAlert("The incident ID must be a number.");
                return;
            }
            for (Incident incident : list) {
                if (incident.getId() == id) {
                    filtered.add(incident);
                }
            }
        }
        tableIncidents.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    void onCreate() {
        try {
            IncidentModalController ctrl = openModal("New incident", null);
            if (ctrl.isSaved()) {
                loadTable();
            }
        } catch (Exception e) {
            showAlert("The dialog could not be opened: " + e.getMessage());
        }
    }

    @FXML
    void onEdit() {
        Incident selected = tableIncidents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select an incident to edit.");
            return;
        }
        try {
            IncidentModalController ctrl = openModal("Edit incident", selected);
            if (ctrl.isSaved()) {
                loadTable();
            }
        } catch (Exception e) {
            showAlert("The dialog could not be opened: " + e.getMessage());
        }
    }

    @FXML
    void onDelete() {
        Incident selected = tableIncidents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select an incident to delete.");
            return;
        }
        if (!Dialogs.confirm("Delete the incident " + selected.getId() + "?")) {
            return;
        }
        String error = incidentService.deleteIncident(selected.getId());
        if (error == null) {
            loadTable();
        } else {
            showAlert(error);
        }
    }

    // Helper: opens the modal’s FXML and returns its controller
    private IncidentModalController openModal(String title, Incident incident) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/company/modal-incident.fxml"));
        Parent root = loader.load();
        IncidentModalController ctrl = loader.getController();
        ctrl.setIncident(incident);

        Scene modalScene = new Scene(root);

        URL cssUrl = getClass().getResource("/com/company/css/app.css");
        if (cssUrl != null) {
            modalScene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage modalStage = new Stage();
        modalStage.setTitle(title);
        modalStage.setScene(modalScene);
        modalStage.initModality(Modality.APPLICATION_MODAL);

        modalStage.initOwner(tableIncidents.getScene().getWindow());
        modalStage.showAndWait();

        return ctrl;
    }

    @FXML
    private void clearFilter() {
        loadTable();
    }

    private void showAlert(String message) {
        Dialogs.warning(message);
    }
}
