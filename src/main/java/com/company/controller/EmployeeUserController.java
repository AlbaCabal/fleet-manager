package com.company.controller;

import com.company.model.Employee;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.text.SimpleDateFormat;

public class EmployeeUserController {

    @FXML private Label lblJobPosition;
    @FXML private Label lblJobCategory;
    @FXML private Label lblNationalId;
    @FXML private Label lblName;
    @FXML private Label lblLastNames;
    @FXML private Label lblEmailCorp;
    @FXML private Label lblPersonalEmail;
    @FXML private Label lblPhone;
    @FXML private Label lblAddress;
    @FXML private Label lblSocialSecurityNumber;
    @FXML private Label lblBirthDate;
    @FXML private Label lblStartDate;
    @FXML private Label lblEndDate;
    @FXML private Label lblEmploymentStatus;

    private static final String EMPTY = "---";

    @FXML
    public void initialize() {
        Employee employee = SessionManager.getInstance().getEmployeeLoggedIn();
        if (employee != null) {
            fillFields(employee);
        }
    }

    // Fill in all the fields with the employee's details
    private void fillFields(Employee e) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        lblJobPosition.setText(String.valueOf(e.getCurrentPositionId()));
        lblJobCategory.setText(String.valueOf(e.getCurrentCategoryId()));
        lblNationalId.setText(e.getNationalId());
        lblName.setText(e.getName());
        lblLastNames.setText(e.getSurnames());
        lblEmailCorp.setText(e.getCorporateEmail());
        lblPersonalEmail.setText(orEmpty(e.getPersonalEmail()));
        lblPhone.setText(orEmpty(e.getPhone()));
        lblAddress.setText(orEmpty(e.getAddress()));
        lblSocialSecurityNumber.setText(orEmpty(e.getSocialSecurityNumber()));
        lblBirthDate.setText(e.getBirthDate() != null ? dateFormat.format(e.getBirthDate()) : EMPTY);
        lblStartDate.setText(e.getStartDate() != null ? e.getStartDate().toString() : EMPTY);
        lblEndDate.setText(e.getEndDate() != null ? e.getEndDate().toString() : EMPTY);
        lblEmploymentStatus.setText(orEmpty(e.getEmploymentStatus()));
    }

    private static String orEmpty(String value) {
        return value == null || value.isBlank() ? EMPTY : value;
    }
}
