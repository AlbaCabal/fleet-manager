package com.company.database;

import com.company.model.Company;

import java.sql.*;
import java.util.ArrayList;

public class CompanyDAO implements GenericDAO<Company, Long> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all companies stored in the database.
     * @return a list of Company objects
     */
    @Override
    public ArrayList<Company> getAll() {
        ArrayList<Company> list = new ArrayList<>();
        String sql = "SELECT id, legal_name, trade_name, legal_form, tax_id, " +
                "tax_address, phone, email FROM company";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Company company = new Company(
                        rs.getLong("id"),
                        rs.getString("legal_name"),
                        rs.getString("trade_name"),
                        rs.getString("legal_form"),
                        rs.getString("tax_id"),
                        rs.getString("tax_address"),
                        rs.getString("phone"),
                        rs.getString("email")
                );
                list.add(company);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all companies: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new company in the database.
     * @param company object Company to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(Company company) {
        String sql = "INSERT INTO company (legal_name, trade_name, legal_form, tax_id, " +
                "tax_address, phone, email) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, company.getLegalName());
            pstmt.setString(2, company.getTradeName());
            pstmt.setString(3, company.getLegalForm());
            pstmt.setString(4, company.getTaxId());
            pstmt.setString(5, company.getTaxAddress());
            pstmt.setString(6, company.getPhone());
            pstmt.setString(7, company.getEmail());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        company.setId(generatedId);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting company: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete a company by its ID.
     * @param id the company's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM company WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting the company with id " + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Search for a company by its ID.
     * @param id the company's identifier
     * @return the Company object if found, null otherwise
     */
    @Override
    public Company searchById(Long id) {
        String sql = "SELECT id, legal_name, trade_name, legal_form, tax_id, " +
                "tax_address, phone, email FROM company WHERE id = ?";
        Company company = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    company = new Company(
                            rs.getLong("id"),
                            rs.getString("legal_name"),
                            rs.getString("trade_name"),
                            rs.getString("legal_form"),
                            rs.getString("tax_id"),
                            rs.getString("tax_address"),
                            rs.getString("phone"),
                            rs.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the company with id " + id + " : " + e.getMessage());
        }
        return company;
    }

    /**
     * Search company by its trade name.
     * @param name trade name
     * @return the Company object found or null
     */
    @Override
    public Company searchByName(String name) {
        String sql = "SELECT id, legal_name, trade_name, legal_form, tax_id, " +
                "tax_address, phone, email FROM company WHERE upper(trade_name) = ?";
        Company company = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, name.toUpperCase());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    company = new Company(
                            rs.getLong("id"),
                            rs.getString("legal_name"),
                            rs.getString("trade_name"),
                            rs.getString("legal_form"),
                            rs.getString("tax_id"),
                            rs.getString("tax_address"),
                            rs.getString("phone"),
                            rs.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the company with trade name " + name + " : " + e.getMessage());
        }
        return company;
    }

    /**
     * Update an existing company data in the database.
     * @param company object Company to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(Company company) {
        String sql = "UPDATE company SET legal_name = ?, trade_name = ?, legal_form = ?, " +
                "tax_id = ?, tax_address = ?, phone = ?, email = ? WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, company.getLegalName());
            pstmt.setString(2, company.getTradeName());
            pstmt.setString(3, company.getLegalForm());
            pstmt.setString(4, company.getTaxId());
            pstmt.setString(5, company.getTaxAddress());
            pstmt.setString(6, company.getPhone());
            pstmt.setString(7, company.getEmail());
            pstmt.setLong(8, company.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating company: " + e.getMessage());
            return false;
        }
    }
}