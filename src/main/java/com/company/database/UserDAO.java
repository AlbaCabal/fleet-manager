package com.company.database;

import com.company.model.User;
import com.company.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class UserDAO implements GenericDAO<User, Long> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all users stored in the database.
     * @return a list of User objects
     */
    @Override
    public ArrayList<User> getAll() {
        ArrayList<User> list = new ArrayList<>();
        String sql = "SELECT id, employee_id, username, password_hash, active, role_id FROM user";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                User user = new User(
                        rs.getLong("id"),
                        rs.getLong("employee_id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getBoolean("active"),
                        rs.getLong("role_id")
                );
                list.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all users: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new user in the database.
     * @param user object User to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(User user) {
        String sql = "INSERT INTO user (employee_id, username, password_hash, active, role_id) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, user.getEmployeeId());
            pstmt.setString(2, user.getUsername());
            pstmt.setString(3, user.getPasswordHash());
            pstmt.setBoolean(4, user.isActive());
            pstmt.setLong(5, user.getRoleId());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        user.setId(generatedId);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting user: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete a user by its ID.
     * @param id the User's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM user WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user with id " + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for a user by its ID.
     * @param id the user's identifier
     * @return the User object if found, null otherwise
     */
    @Override
    public User searchById(Long id) {
        String sql = "SELECT id, employee_id, username, password_hash, active, role_id FROM user WHERE id = ?";
        User user = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    user = new User(
                            rs.getLong("id"),
                            rs.getLong("employee_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getBoolean("active"),
                            rs.getLong("role_id")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving user with id " + id + " : " + e.getMessage());
        }
        return user;
    }

    /**
     * Search user by username.
     * @param username of the user
     * @return the User object found or null
     */
    @Override
    public User searchByName(String username) {
        String sql = "SELECT id, employee_id, username, password_hash, active, role_id FROM user WHERE upper(username) = ?";
        User user = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, username.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    user = new User(
                            rs.getLong("id"),
                            rs.getLong("employee_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getBoolean("active"),
                            rs.getLong("role_id")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving user with username " + username + " : " + e.getMessage());
        }
        return user;
    }

    /**
     * Update an existing User data in the database.
     * @param user object User to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(User user) {
        String sql = "UPDATE user SET employee_id = ?, username = ?, password_hash = ?, active = ?, role_id = ? WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, user.getEmployeeId());
            pstmt.setString(2, user.getUsername());
            pstmt.setString(3, user.getPasswordHash());
            pstmt.setBoolean(4, user.isActive());
            pstmt.setLong(5, user.getRoleId());
            pstmt.setLong(6, user.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        }
    }

    /**
     * Authenticates a user: looks up the active user by username and checks the password
     * against the stored salted hash (see {@link PasswordHasher}).
     * @param username of the user
     * @param password plain-text password typed by the user
     * @return the User if the credentials are valid, null otherwise
     */
    public User login(String username, String password) {
        String sql = "SELECT id, employee_id, username, password_hash, active, role_id "
                + "FROM user WHERE username = ? AND active = TRUE";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User(
                            rs.getLong("id"),
                            rs.getLong("employee_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getBoolean("active"),
                            rs.getLong("role_id")
                    );
                    if (PasswordHasher.verify(password, user.getPasswordHash())) {
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error logging in: " + e.getMessage());
        }
        return null;
    }
}
