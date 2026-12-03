package com.company.controller;

import com.company.model.Employee;
import com.company.model.User;

public class SessionManager {
    private static SessionManager instance;
    private User user;
    private Employee employeeLoggedIn;
    private MenuController menuController;

    private SessionManager() {
    }

    public MenuController getMenuController() {
        return menuController;
    }

    public void setMenuController(MenuController menuController) {
        this.menuController = menuController;
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // If we log in, this attribute is set
    public void login(User user) {
        this.user = user;
        this.employeeLoggedIn = null;
    }

    // The username will be null when no user is authenticated, or when this method is called
    public void logout() {
        this.user = null;
        this.employeeLoggedIn = null;

        if (menuController != null) {
            menuController.hideMenu();
        }
    }

    public boolean isLogged() {
        return user != null;
    }

    public User getUser() {
        return user;
    }

    public Employee getEmployeeLoggedIn() {
        return employeeLoggedIn;
    }

    public SessionManager setEmployeeLoggedIn(Employee employeeLoggedIn) {
        this.employeeLoggedIn = employeeLoggedIn;
        return this;
    }
}

