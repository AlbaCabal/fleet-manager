package com.company.controller;

import com.company.model.Vehicle;
import com.company.util.Dialogs;
import com.company.service.VehicleService;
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
import java.util.ArrayList;

public class VehicleAdminController {
    @FXML private TableView<Vehicle> tableVehicles;
    @FXML private TableColumn<Vehicle, String> colLicensePlate;
    @FXML private TableColumn<Vehicle, String> colModel;
    @FXML private TableColumn<Vehicle, String> colKilometers;
    @FXML private TableColumn<Vehicle, String> colSeats;
    @FXML private TableColumn<Vehicle, String> colFuelType;
    @FXML private TableColumn<Vehicle, String> colAvailable;
    @FXML private TableColumn<Vehicle, String> colTransmissionType;
    @FXML private TableColumn<Vehicle, String> colOfficeId;

    @FXML private Button btnCreate;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;
    
    @FXML private ComboBox<String> cbFilter;
    @FXML private TextField txtSearch;

    private final VehicleService vehicleService = new VehicleService();
    private ArrayList<Vehicle> list = new ArrayList<>();

    public VehicleAdminController() {
    }

    @FXML
    public void initialize() {
        configureColumns();
        configureOpcFilter();
        loadTable();
        tableVehicles.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void configureColumns() {
        colLicensePlate.setCellValueFactory(new PropertyValueFactory<>("licensePlate"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colKilometers.setCellValueFactory(new PropertyValueFactory<>("kilometers"));
        colSeats.setCellValueFactory(new PropertyValueFactory<>("seats"));
        colFuelType.setCellValueFactory(new PropertyValueFactory<>("fuelType"));
        colAvailable.setCellValueFactory(new PropertyValueFactory<>("availability"));
        colTransmissionType.setCellValueFactory(new PropertyValueFactory<>("transmissionType"));
        colOfficeId.setCellValueFactory(new PropertyValueFactory<>("officeId"));
    }

    private void configureOpcFilter() {
        cbFilter.setItems(FXCollections.observableArrayList("LicensePlate", "Office"));
        cbFilter.getSelectionModel().selectFirst();
    }

    private void loadTable() {
        list = vehicleService.getAll();
        tableVehicles.setItems(FXCollections.observableArrayList(list));
        tableVehicles.refresh();
    }

    @FXML
    void applyFilter() {
        String option = cbFilter.getValue();
        String text  = txtSearch.getText().trim();

        if (text.isEmpty()) {
            tableVehicles.setItems(FXCollections.observableArrayList(list));
            return;
        }

        ArrayList<Vehicle> filtered = new ArrayList<>();
        if ("LicensePlate".equals(option)) {
            Vehicle found = vehicleService.getByLicensePlate(text);
            if (found != null) {
                filtered.add(found);
            }
        } else {
            long idOffice;
            try {
                idOffice = Long.parseLong(text);
            } catch (NumberFormatException e) {
                showAlert("The office ID must be a number.");
                return;
            }
            filtered = vehicleService.getByOffice(idOffice);
        }
        tableVehicles.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    void clearFilter() {
        loadTable();
    }

    @FXML
    void onCreate() {
        try {
            VehicleModalController ctrl = openModal("New vehicle", null);

            if (ctrl.isSaved()) {
                // The modal itself has already called `vehicleService.createVehicle(...)`
                loadTable();
            }
        } catch (Exception e) {
            showAlert("The dialog could not be opened: " + e.getMessage());
        }
    }

    @FXML
    void onEdit() {
        Vehicle selected = tableVehicles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a vehicle to edit.");
            return;
        }
        try {
            VehicleModalController ctrl = openModal("Edit vehicle", selected);

            if (ctrl.isSaved()) {
                // The modal itself has already called `vehicleService.updateVehicle(...)`
                loadTable();
            }
        } catch (Exception e) {
            showAlert("The dialog could not be opened: " + e.getMessage());
        }
    }

    @FXML
    void onDelete() {
        Vehicle selected = tableVehicles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a vehicle to delete.");
            return;
        }
        if (!Dialogs.confirm("Delete the vehicle " + selected.getLicensePlate() + "?")) {
            return;
        }
        String error = vehicleService.deleteVehicle(selected.getLicensePlate());
        if (error == null) {
            loadTable();
        } else {
            showAlert(error);
        }
    }

    private void showAlert(String message) {
        Dialogs.warning(message);
    }

    // Helper: opens the modal’s FXML and returns its controller
    private VehicleModalController openModal(String title, Vehicle vehicle) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/company/modal-vehicle.fxml"));
        Parent root = loader.load();
        VehicleModalController ctrl = loader.getController();
        ctrl.setVehicle(vehicle);

        Scene modalScene = new Scene(root);

        URL cssUrl = getClass().getResource("/com/company/css/app.css");
        if (cssUrl != null) {
            modalScene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage modalStage = new Stage();
        modalStage.setTitle(title);
        modalStage.setScene(modalScene);
        modalStage.initModality(Modality.APPLICATION_MODAL);

        modalStage.initOwner(tableVehicles.getScene().getWindow());
        modalStage.showAndWait();

        return ctrl;
    }
}
