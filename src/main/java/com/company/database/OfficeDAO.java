package com.company.database;

import com.company.model.Office;

import java.sql.*;
import java.util.ArrayList;

public class OfficeDAO implements GenericDAO<Office, Long> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Get all offices stored in the database.
     * @return a list of Office objects
     */
    @Override
    public ArrayList<Office> getAll() {
        ArrayList<Office> list = new ArrayList<>();
        String sql = "SELECT id, company_id, type, contact_email, " +
                "street, number, postal_code, city, province FROM office";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Office office = new Office(
                        rs.getLong("id"),
                        rs.getLong("company_id"),
                        rs.getString("type"),
                        rs.getString("contact_email"),
                        rs.getString("street"),
                        rs.getString("number"),
                        rs.getString("postal_code"),
                        rs.getString("city"),
                        rs.getString("province")
                );
                list.add(office);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all offices: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new office in the database.
     * @param office object Office to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(Office office) {
        String sql = "INSERT INTO office (company_id, type, contact_email, " +
                "street, number, postal_code, city, province) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, office.getCompanyId());
            pstmt.setString(2, office.getType());
            pstmt.setString(3, office.getContactEmail());
            pstmt.setString(4, office.getStreet());
            pstmt.setString(5, office.getNumber());
            pstmt.setString(6, office.getPostalCode());
            pstmt.setString(7, office.getCity());
            pstmt.setString(8, office.getProvince());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        office.setId(generatedId);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting office: " + e.getMessage());

        }
        return false;
    }

    /**
     * Delete an office by its ID.
     * @param id the office's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM office WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting office with id " + id + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for an office by its ID.
     * @param id the office's identifier
     * @return the Office object if found, null otherwise
     */
    @Override
    public Office searchById(Long id) {
        String sql = "SELECT id, company_id, type, contact_email, " +
                "street, number, postal_code, city, province FROM office WHERE id = ?";
        Office office = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    office = new Office(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getString("type"),
                            rs.getString("contact_email"),
                            rs.getString("street"),
                            rs.getString("number"),
                            rs.getString("postal_code"),
                            rs.getString("city"),
                            rs.getString("province")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving office with id " + id + ": " + e.getMessage());
        }
        return office;
    }

    /**
     * Search office by type.
     * @param type of office (main, branch)
     * @return the Office object found or null
     */
    @Override
    public Office searchByName(String type) {
        String sql = "SELECT id, company_id, type, contact_email, " +
                "street, number, postal_code, city, province FROM office WHERE upper(type) = ?";
        Office office = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, type.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    office = new Office(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getString("type"),
                            rs.getString("contact_email"),
                            rs.getString("street"),
                            rs.getString("number"),
                            rs.getString("postal_code"),
                            rs.getString("city"),
                            rs.getString("province")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving office with type " + type + ": " + e.getMessage());
        }
        return office;
    }

    /**
     * Update an existing Office data in the database.
     * @param office object Office to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(Office office) {
        String sql = "UPDATE office SET company_id = ?, type = ?, contact_email = ?, " +
                "street = ?, number = ?, postal_code = ?, city = ?, province = ? " +
                "WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, office.getCompanyId());
            pstmt.setString(2, office.getType());
            pstmt.setString(3, office.getContactEmail());
            pstmt.setString(4, office.getStreet());
            pstmt.setString(5, office.getNumber());
            pstmt.setString(6, office.getPostalCode());
            pstmt.setString(7, office.getCity());
            pstmt.setString(8, office.getProvince());
            pstmt.setLong(9, office.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating office: " + e.getMessage());
            return false;
        }
    }
}