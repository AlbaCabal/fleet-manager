package com.company.controller;

import com.company.database.EmployeeDAO;
import com.company.database.RoleDAO;
import com.company.database.UserDAO;
import com.company.model.Employee;
import com.company.model.Role;
import com.company.model.User;
import com.company.util.MoveScenes;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    private static final String ADMIN_ROLE = "Administrator";

    @FXML private TextField txtUser;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final UserDAO userDAO = new UserDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final RoleDAO roleDAO = new RoleDAO();

    @FXML
    private void login() {
        String username = txtUser.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please complete all the fields");
            return;
        }

        User user = userDAO.login(username, password);
        if (user == null) {
            lblError.setText("Incorrect username or password");
            return;
        }

        Employee employee = employeeDAO.searchById(user.getEmployeeId());
        Role role = roleDAO.searchById(user.getRoleId());
        if (employee == null || role == null) {
            lblError.setText("The user's session could not be loaded");
            return;
        }

        SessionManager.getInstance().login(user);
        SessionManager.getInstance().setEmployeeLoggedIn(employee);

        boolean isAdmin = ADMIN_ROLE.equalsIgnoreCase(role.getName());
        MenuController menuController = MoveScenes.changeScene(isAdmin ? "menu-admin" : "menu-user", "Fleet Manager");
        if (menuController == null) {
            lblError.setText("The application window could not be loaded");
            SessionManager.getInstance().logout();
            return;
        }
        SessionManager.getInstance().setMenuController(menuController);
        menuController.showMenu();
        menuController.goProfile();
    }
}
