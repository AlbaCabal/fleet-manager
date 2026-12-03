package com.company.database;

import com.company.model.Department;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DepartmentDAO implements GenericDAO<Department, Long> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Retrieve all the departments stored in the database.
     * @return a list of Department objects
     */
    @Override
    public ArrayList<Department> getAll() {
        ArrayList<Department> list = new ArrayList<>();
        String sql = "SELECT id, company_id, code, name, description FROM department";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Department dep = new Department(
                        rs.getLong("id"),
                        rs.getLong("company_id"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getString("description")
                );
                list.add(dep);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving departments: " + e.getMessage());
        }
        return list;
    }

    /**
     * Inserts a new department into the database.
     * @param dep Department object to be inserted
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(Department dep) {
        String sql = "INSERT INTO department (company_id, code, name, description) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, dep.getCompanyId());
            pstmt.setString(2, dep.getCode());
            pstmt.setString(3, dep.getName());
            pstmt.setString(4, dep.getDescription());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error inserting the department: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a department by its ID.
     * @param id the department’s identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM department WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting the department with id " + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for a department by its ID.
     * @param id the department’s identifier
     * @return a Department object if found, null otherwise
     */
    @Override
    public Department searchById(Long id) {
        String sql = "SELECT id, company_id, code, name, description FROM department WHERE id = ?";
        Department dep = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    dep = new Department(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getString("code"),
                            rs.getString("name"),
                            rs.getString("description")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving the department with id " + id + " : " + e.getMessage());
        }
        return dep;
    }

    /**
     * Searches for a department by its name.
     * @param name the department’s name
     * @return the Department object found or null
     */
    @Override
    public Department searchByName(String name) {
        String sql = "SELECT id, company_id, code, name, description FROM department WHERE upper(name) = ?";
        Department dep = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, name.toUpperCase());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    dep = new Department(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getString("code"),
                            rs.getString("name"),
                            rs.getString("description")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving the department with name " + name + " : " + e.getMessage());
        }
        return dep;
    }

    /**
     * Updates an existing department in the database.
     * @param dep object containing the updated data
     * @return true if the update was successful, false otherwise
     */
    @Override
    public boolean update(Department dep) {
        String sql = "UPDATE department SET company_id = ?, code = ?, name = ?, description = ? WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, dep.getCompanyId());
            pstmt.setString(2, dep.getCode());
            pstmt.setString(3, dep.getName());
            pstmt.setString(4, dep.getDescription());
            pstmt.setLong(5, dep.getId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating department: " + e.getMessage());
            return false;
        }
    }
}
