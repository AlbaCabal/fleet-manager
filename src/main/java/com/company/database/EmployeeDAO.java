package com.company.database;

import com.company.model.Employee;

import java.sql.*;
import java.util.ArrayList;

public class EmployeeDAO implements GenericDAO<Employee, Long> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    private static final String SELECT_BASE =
            "SELECT id, national_id, first_name, last_name, current_position_id, current_category_id, " +
                    "corporate_email, personal_email, phone, address, social_security_number, " +
                    "birth_date, start_date, end_date, employment_status FROM employee";

    private Employee map(ResultSet rs) throws SQLException {
        Date dateBirth = rs.getDate("birth_date");
        return new Employee(
                rs.getString("national_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getLong("id"),
                rs.getLong("current_position_id"),
                rs.getLong("current_category_id"),
                rs.getString("corporate_email"),
                rs.getString("personal_email"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("social_security_number"),
                dateBirth != null ? new java.util.Date(dateBirth.getTime()) : null,
                rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null,
                rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null,
                rs.getString("employment_status")
        );
    }

    /**
     * Get all employees stored in the database.
     * @return a list of Employee objects
     */
    @Override
    public ArrayList<Employee> getAll() {
        ArrayList<Employee> list = new ArrayList<>();

        try (PreparedStatement pstmt = con().prepareStatement(SELECT_BASE);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all employees: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new employee in the database.
     * @param employee object Employee to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(Employee employee) {
        String sql = "INSERT INTO employee (national_id, first_name, last_name, current_position_id, current_category_id, " +
                "corporate_email, personal_email, phone, address, social_security_number, " +
                "birth_date, start_date, end_date, employment_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, employee.getNationalId());
            pstmt.setString(2, employee.getName());
            pstmt.setString(3, employee.getSurnames());
            pstmt.setLong(4, employee.getCurrentPositionId());
            pstmt.setLong(5, employee.getCurrentCategoryId());
            pstmt.setString(6, employee.getCorporateEmail());
            pstmt.setString(7, employee.getPersonalEmail());
            pstmt.setString(8, employee.getPhone());
            pstmt.setString(9, employee.getAddress());
            pstmt.setString(10, employee.getSocialSecurityNumber());

            if (employee.getBirthDate() != null) {
                pstmt.setDate(11, new Date(employee.getBirthDate().getTime()));
            } else {
                pstmt.setNull(11, Types.DATE);
            }

            if (employee.getStartDate() != null) {
                pstmt.setDate(12, Date.valueOf(employee.getStartDate()));
            } else {
                pstmt.setNull(12, Types.DATE);
            }

            if (employee.getEndDate() != null) {
                pstmt.setDate(13, Date.valueOf(employee.getEndDate()));
            } else {
                pstmt.setNull(13, Types.DATE);
            }

            pstmt.setString(14, employee.getEmploymentStatus());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        employee.setId(generatedId);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting employee: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete an employee by its ID.
     * @param id the employee's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM employee WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting the employee with id " + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for an employee by its ID.
     * @param id the employee's identifier
     * @return the Employee object if found, null otherwise
     */
    @Override
    public Employee searchById(Long id) {
        String sql = SELECT_BASE + " WHERE id = ?";
        Employee employee = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) employee = map(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the employee with id " + id + " : " + e.getMessage());
        }
        return employee;
    }

    /**
     * Search employee by its national id.
     * @param national_id national id
     * @return the Employee object found or null
     */
    @Override
    public Employee searchByName(String national_id) {
        String sql = SELECT_BASE + " WHERE upper(national_id) = ?";
        Employee employee = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, national_id.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) employee = map(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the employee with national id " + national_id + " : " + e.getMessage());
        }
        return employee;
    }

    /**
     * Update an existing employee data in the database.
     * @param employee object Employee to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(Employee employee) {
        String sql = "UPDATE employee SET first_name = ?, last_name = ?, current_position_id = ?, current_category_id = ?, " +
                "corporate_email = ?, personal_email = ?, phone = ?, address = ?, social_security_number = ?, " +
                "birth_date = ?, start_date = ?, end_date = ?, employment_status = ? WHERE national_id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getSurnames());
            pstmt.setLong(3, employee.getCurrentPositionId());
            pstmt.setLong(4, employee.getCurrentCategoryId());
            pstmt.setString(5, employee.getCorporateEmail());
            pstmt.setString(6, employee.getPersonalEmail());
            pstmt.setString(7, employee.getPhone());
            pstmt.setString(8, employee.getAddress());
            pstmt.setString(9, employee.getSocialSecurityNumber());

            if (employee.getBirthDate() != null) {
                pstmt.setDate(10, new Date(employee.getBirthDate().getTime()));
            } else {
                pstmt.setNull(10, Types.DATE);
            }

            if (employee.getStartDate() != null) {
                pstmt.setDate(11, Date.valueOf(employee.getStartDate()));
            } else {
                pstmt.setNull(11, Types.DATE);
            }

            if (employee.getEndDate() != null) {
                pstmt.setDate(12, Date.valueOf(employee.getEndDate()));
            } else {
                pstmt.setNull(12, Types.DATE);
            }

            pstmt.setString(13, employee.getEmploymentStatus());
            pstmt.setString(14, employee.getNationalId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating the employee: " + e.getMessage());
            return false;
        }
    }


    /**
     * Search for all employees with a specific job position.
     * @param jobPositionId job position id
     * @return list of employees with the same job position
     */
    public ArrayList<Employee> searchByJobPosition(long jobPositionId) {
        return searchByField("current_position_id", jobPositionId);
    }


    /**
     * Search for all employees in a specific job category.
     * @param jobCategoryId job category id
     * @return list of employees with the same job category
     */
    public ArrayList<Employee> searchByJobCategory(long jobCategoryId) {
        return searchByField("current_category_id", jobCategoryId);
    }

    /**
     * Searches for employees by a long-valued field.
     * @param field the name of the field to search by
     * @param value the long value to match
     * @return a list of employees matching the specified field and value
     */
    private ArrayList<Employee> searchByField(String field, long value) {
        ArrayList<Employee> list = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE " + field + " = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, value);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving employees by " + field + " " + value + " : " + e.getMessage());
        }
        return list;
    }

    /**
     * Deletes an employee using their national ID.
     * @param national_id the national ID of the employee to delete
     * @return {@code true} if the employee was successfully deleted, {@code false} otherwise
     */
    public boolean deleteByNationalId(String national_id) {
        String sql = "DELETE FROM employee WHERE national_id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, national_id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting the employee with national ID " + national_id + " : " + e.getMessage());
            return false;
        }
    }
}