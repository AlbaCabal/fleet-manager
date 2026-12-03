module com.company.fleetManager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.junit.jupiter.api;

    opens com.company to javafx.fxml;
    opens com.company.controller to javafx.fxml;
    opens com.company.model to javafx.base, javafx.fxml;
    opens com.company.database to org.junit.platform.commons;

    exports com.company;
    exports com.company.controller;
    exports com.company.model;
    exports com.company.database;
    exports com.company.service;
    exports com.company.util;
}
