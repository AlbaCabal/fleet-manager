package com.company.controller;

import com.company.model.Employee;
import com.company.service.EmployeeService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Date;

public class EmployeeModalController {

    @FXML private Label lblTitle;
    @FXML private TextField txtNationalId;
    @FXML private TextField txtName;
    @FXML private TextField txtLastNames;
    @FXML private TextField txtJobPosition;
    @FXML private TextField txtJobCategory;
    @FXML private TextField txtEmailCorp;
    @FXML private TextField txtPersonalEmail;
    @FXML private TextField txtPhone;
    @FXML private TextField txtAddress;
    @FXML private TextField txtSocialSecurityNumber;
    @FXML private TextField txtDateBirth;
    @FXML private TextField txtStartDate;
    @FXML private TextField txtEndDate;
    @FXML private TextField txtEmploymentStatus;

    @FXML private Label lblError;

    // STRICT so that impossible dates such as 31/02/2020 are rejected
    private static final DateTimeFormatter DTF =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Employee employee;
    private boolean editing;
    private boolean saved = false;
    private final EmployeeService employeeService = new EmployeeService();

    /**
     * Called from EmployeeAdminController.
     * @param employee the employee to edit, or null to create a new one
     */
    public void setEmployee(Employee employee) {
        this.editing = employee != null;

        if (editing) {
            this.employee = employee;
            lblTitle.setText("Edit employee");
            txtNationalId.setText(employee.getNationalId());
            txtNationalId.setDisable(true);
            txtName.setText(employee.getName());
            txtLastNames.setText(employee.getSurnames());
            txtJobPosition.setText(String.valueOf(employee.getCurrentPositionId()));
            txtJobCategory.setText(String.valueOf(employee.getCurrentCategoryId()));
            txtEmailCorp.setText(safe(employee.getCorporateEmail()));
            txtPersonalEmail.setText(safe(employee.getPersonalEmail()));
            txtPhone.setText(safe(employee.getPhone()));
            txtAddress.setText(safe(employee.getAddress()));
            txtSocialSecurityNumber.setText(safe(employee.getSocialSecurityNumber()));
            txtDateBirth.setText(employee.getBirthDate() != null
                    ? new java.sql.Date(employee.getBirthDate().getTime()).toLocalDate().format(DTF) : "");
            txtStartDate.setText(employee.getStartDate() != null
                    ? employee.getStartDate().format(DTF) : "");
            txtEndDate.setText(employee.getEndDate() != null
                    ? employee.getEndDate().format(DTF) : "");
            txtEmploymentStatus.setText(safe(employee.getEmploymentStatus()));
        } else {
            // CREATE -- fields empty
            lblTitle.setText("New employee");
            this.employee = new Employee();
        }
    }

    public Employee getEmployee() { return employee; }
    public boolean isSaved()   { return saved; }

    @FXML
    private void save() {
        // Required fields
        if (txtNationalId.getText().isBlank() ||
                txtName.getText().isBlank() ||
                txtLastNames.getText().isBlank() ||
                txtJobPosition.getText().isBlank() ||
                txtJobCategory.getText().isBlank() ||
                txtEmailCorp.getText().isBlank() ||
                txtStartDate.getText().isBlank()) {
            lblError.setText("Fill in all required fields.");
            return;
        }

        // Validate IDs
        long jobPositionId;
        long jobCategoryId;
        try {
            jobPositionId = Long.parseLong(txtJobPosition.getText().trim());
            jobCategoryId = Long.parseLong(txtJobCategory.getText().trim());
        } catch (NumberFormatException e) {
            lblError.setText("The job position ID and the job category ID must be numeric.");
            return;
        }

        // Validate dates
        Date birthDate = null;
        LocalDate startDate;
        LocalDate endDate = null;
        try {
            if (!txtDateBirth.getText().isBlank()) {
                birthDate = java.sql.Date.valueOf(LocalDate.parse(txtDateBirth.getText().trim(), DTF));
            }
        } catch (DateTimeParseException e) {
            lblError.setText("The date of birth is not valid. Use dd/MM/yyyy.");
            return;
        }
        try {
            startDate = LocalDate.parse(txtStartDate.getText().trim(), DTF);
        } catch (DateTimeParseException e) {
            lblError.setText("The start date is not valid. Use dd/MM/yyyy.");
            return;
        }
        try {
            if (!txtEndDate.getText().isBlank()) {
                endDate = LocalDate.parse(txtEndDate.getText().trim(), DTF);
            }
        } catch (DateTimeParseException e) {
            lblError.setText("The end date is not valid. Use dd/MM/yyyy.");
            return;
        }

        // Work on a copy: the object shown in the table is only replaced after a successful save
        Employee candidate = new Employee();
        candidate.setId(employee.getId());
        candidate.setNationalId(txtNationalId.getText().trim().toUpperCase());
        candidate.setName(txtName.getText().trim());
        candidate.setSurnames(txtLastNames.getText().trim());
        candidate.setCurrentPositionId(jobPositionId);
        candidate.setCurrentCategoryId(jobCategoryId);
        candidate.setCorporateEmail(txtEmailCorp.getText().trim());
        candidate.setPersonalEmail(txtPersonalEmail.getText().trim());
        candidate.setPhone(txtPhone.getText().trim());
        candidate.setAddress(txtAddress.getText().trim());
        candidate.setSocialSecurityNumber(txtSocialSecurityNumber.getText().trim());
        candidate.setBirthDate(birthDate);
        candidate.setStartDate(startDate);
        candidate.setEndDate(endDate);
        candidate.setEmploymentStatus(txtEmploymentStatus.getText().trim());

        String error = editing
                ? employeeService.updateEmployee(candidate)
                : employeeService.createEmployee(candidate);

        if (error != null) {
            lblError.setText(error);
        } else {
            employee = candidate;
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
        Stage stage = (Stage) txtNationalId.getScene().getWindow();
        stage.close();
    }

    private String safe(String value) {
        return value != null ? value : "";
    }
}
