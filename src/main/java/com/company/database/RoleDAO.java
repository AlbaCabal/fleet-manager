package com.company.database;

import com.company.model.Role;

import java.sql.*;
import java.util.ArrayList;

public class RoleDAO implements GenericDAO<Role, Long> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all roles stored in the database.
     * @return a list of Role objects
     */
    @Override
    public ArrayList<Role> getAll() {
        ArrayList<Role> list = new ArrayList<>();
        String sql = "SELECT id, name FROM role";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Role role = new Role(
                        rs.getLong("id"),
                        rs.getString("name")
                );
                list.add(role);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all roles: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new role in the database.
     * @param role object Role to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(Role role) {
        String sql = "INSERT INTO role (name) VALUES (?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, role.getName());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        role.setId(generatedId);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting role: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete a role by its ID.
     * @param id the Role's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM role WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting role with id " + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for a role by its ID.
     * @param id the role's identifier
     * @return the Role object if found, null otherwise
     */
    @Override
    public Role searchById(Long id) {
        String sql = "SELECT id, name FROM role WHERE id = ?";
        Role role = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    role = new Role(
                            rs.getLong("id"),
                            rs.getString("name")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving role with id " + id + " : " + e.getMessage());
        }
        return role;
    }

    /**
     * Search role by name.
     * @param name of the role
     * @return the Role object found or null
     */
    @Override
    public Role searchByName(String name) {
        String sql = "SELECT id, name FROM role WHERE UPPER(name) = ?";
        Role role = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {
            pstmt.setString(1, name);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    role = new Role(
                            rs.getLong("id"),
                            rs.getString("name")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving role with name " + name + " : " + e.getMessage());
        }
        return role;
    }

    /**
     * Update an existing Role data in the database.
     * @param role object Role to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(Role role) {
        String sql = "UPDATE role SET name = ? WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, role.getName());
            pstmt.setLong(2, role.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating role: " + e.getMessage());
            return false;
        }
    }
}