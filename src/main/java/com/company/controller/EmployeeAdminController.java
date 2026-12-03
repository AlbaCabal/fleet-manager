package com.company.controller;

import com.company.model.Employee;
import com.company.util.Dialogs;
import com.company.service.EmployeeService;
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

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class EmployeeAdminController {

    // Table
    @FXML private TableView<Employee> tableEmployees;
    @FXML private TableColumn<Employee, Long> colJobPosition;
    @FXML private TableColumn<Employee, Long> colJobCategory;
    @FXML private TableColumn<Employee, String> colNationalId;
    @FXML private TableColumn<Employee, String> colName;
    @FXML private TableColumn<Employee, String> colLastNames;
    @FXML private TableColumn<Employee, String> colEmailCorp;
    @FXML private TableColumn<Employee, String> colPersonalEmail;
    @FXML private TableColumn<Employee, String> colPhone;
    @FXML private TableColumn<Employee, String> colAddress;
    @FXML private TableColumn<Employee, String> colSocialSecurityNumber;
    @FXML private TableColumn<Employee, String> colBirthDate;
    @FXML private TableColumn<Employee, String> colStartDate;
    @FXML private TableColumn<Employee, String> colEndDate;
    @FXML private TableColumn<Employee, String> colEmploymentStatus;

    // Buttons CRUD
    @FXML private Button btnCreate;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;

    // Search
    @FXML private ComboBox<String> cbFilter;
    @FXML private TextField txtSearch;

    private final EmployeeService employeeService = new EmployeeService();
    private ArrayList<Employee> completedList = new ArrayList<>();

    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy");

    public EmployeeAdminController() {
    }

    @FXML
    public void initialize() {
        configureColumns();
        configureOpcFilter();
        loadTable();
    }

    private void configureColumns() {
        colJobPosition.setCellValueFactory(new PropertyValueFactory<>("currentPositionId"));
        colJobCategory.setCellValueFactory(new PropertyValueFactory<>("currentCategoryId"));
        colNationalId.setCellValueFactory(new PropertyValueFactory<>("nationalId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colLastNames.setCellValueFactory(new PropertyValueFactory<>("surnames"));
        colEmailCorp.setCellValueFactory(new PropertyValueFactory<>("corporateEmail"));
        colPersonalEmail.setCellValueFactory(new PropertyValueFactory<>("personalEmail"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colSocialSecurityNumber.setCellValueFactory(new PropertyValueFactory<>("socialSecurityNumber"));
        colBirthDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getBirthDate() != null
                        ? SDF.format(data.getValue().getBirthDate()) : "---"));

        colStartDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStartDate() != null
                        ? data.getValue().getStartDate().toString() : "---"));

        colEndDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEndDate() != null
                        ? data.getValue().getEndDate().toString() : "---"));
        colEmploymentStatus.setCellValueFactory(new PropertyValueFactory<>("employmentStatus"));
    }

    private void configureOpcFilter() {
        cbFilter.setItems(FXCollections.observableArrayList("Name", "National ID", "Job Position", "Job Category"));
        cbFilter.getSelectionModel().selectFirst();
    }

    private void loadTable() {
        completedList = employeeService.getAll();
        tableEmployees.setItems(FXCollections.observableArrayList(completedList));
        tableEmployees.refresh();
    }

    // Helper: open the modal FXML and returns its controller
    private EmployeeModalController openModal(String title, Employee employee) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/company/modal-employee.fxml"));
        Parent root = loader.load();
        EmployeeModalController ctrl = loader.getController();
        ctrl.setEmployee(employee);

        Scene modalScene = new Scene(root);

        URL cssUrl = getClass().getResource("/com/company/css/app.css");
        if (cssUrl != null) {
            modalScene.getStylesheets().add(cssUrl.toExternalForm());
        }

        Stage modalStage = new Stage();
        modalStage.setTitle(title);
        modalStage.setScene(modalScene);
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.initOwner(tableEmployees.getScene().getWindow());
        modalStage.showAndWait();

        return ctrl;
    }

    @FXML
    private void onCreate() {
        try {
            EmployeeModalController ctrl = openModal("New employee", null);
            if (ctrl.isSaved()) {
                loadTable();
            }
        } catch (Exception e) {
            showAlert("The dialog could not be opened: " + e.getMessage());
        }
    }

    @FXML
    private void onEdit() {
        Employee selected = tableEmployees.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select an employee to edit.");
            return;
        }
        try {
            EmployeeModalController ctrl = openModal("Edit employee", selected);
            if (ctrl.isSaved()) {
                loadTable();
            }
        } catch (Exception e) {
            showAlert("The dialog could not be opened: " + e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Employee selected = tableEmployees.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select an employee to delete.");
            return;
        }
        if (!Dialogs.confirm("Delete the employee " + selected.getName() + " " + selected.getSurnames() + "?")) {
            return;
        }
        String error = employeeService.deleteEmployee(selected.getNationalId());
        if (error == null) {
            loadTable();
        } else {
            showAlert(error);
        }
    }

    @FXML
    private void applyFilter() {
        String option = cbFilter.getValue();
        String text  = txtSearch.getText().trim();

        if (text.isEmpty()) {
            tableEmployees.setItems(FXCollections.observableArrayList(completedList));
            return;
        }

        ArrayList<Employee> filtered = new ArrayList<>();
        if ("National ID".equals(option)) {
            Employee found = employeeService.getByNationalId(text);
            if (found != null) {
                filtered.add(found);
            }
        } else if ("Name".equals(option)) {
            String textSearch = text.toLowerCase();
            for (Employee e : completedList) {
                if (e.getName() != null &&
                        e.getName().toLowerCase().contains(textSearch)) {
                    filtered.add(e);
                }
            }
        } else {
            long id;
            try {
                id = Long.parseLong(text);
            } catch (NumberFormatException e) {
                showAlert("The " + option.toLowerCase() + " ID must be a number.");
                return;
            }
            filtered = "Job Position".equals(option)
                    ? employeeService.getByJobPosition(id)
                    : employeeService.getByJobCategory(id);
        }
        tableEmployees.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    private void clearFilter() {
        loadTable();
    }

    private void showAlert(String message) {
        Dialogs.warning(message);
    }
}