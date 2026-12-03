package com.company.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Provides the single shared JDBC connection of the application (Singleton).
 * <p>
 * Connection data is read from {@code /config.properties} (classpath). Copy
 * {@code config.properties.example} to {@code config.properties} and fill in your own values.
 */
public class DatabaseConnection {

    private static final int VALIDATION_TIMEOUT_SECONDS = 2;

    private static DatabaseConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private DatabaseConnection() {
        Properties prop = new Properties();
        try (InputStream input = DatabaseConnection.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException(
                        "config.properties was not found. Copy config.properties.example to "
                                + "config.properties and fill in your connection information.");
            }
            prop.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Error reading config.properties", e);
        }

        this.url = "jdbc:mysql://" + prop.getProperty("db.host") + "/" + prop.getProperty("db.name");
        this.user = prop.getProperty("db.user");
        this.password = prop.getProperty("db.password");
    }

    /**
     * Returns the unique instance of this class. If it does not exist yet, it is created.
     * @return unique instance of DatabaseConnection
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Obtains an active connection to the database. If there is none, or the current one is
     * closed or no longer valid (e.g. the server dropped it after being idle), a new one is opened.
     * @return active Connection object
     * @throws SQLException if an error occurs while connecting to the database
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(VALIDATION_TIMEOUT_SECONDS)) {
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }

    /**
     * Closes the current connection to the database, if it is open.
     */
    public synchronized void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing the database connection: " + e.getMessage());
        }
    }
}
