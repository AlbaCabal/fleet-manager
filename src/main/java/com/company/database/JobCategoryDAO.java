package com.company.database;

import com.company.model.JobCategory;

import java.sql.*;
import java.util.ArrayList;

public class JobCategoryDAO implements GenericDAO<JobCategory, Long> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all job categories stored in the database.
     * @return a list of JobCategory objects
     */
    @Override
    public ArrayList<JobCategory> getAll() {
        ArrayList<JobCategory> list = new ArrayList<>();
        String sql = "SELECT id, company_id, agreement, professional_group, level, description FROM job_category";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                JobCategory jobCat = new JobCategory(
                        rs.getLong("id"),
                        rs.getLong("company_id"),
                        rs.getString("agreement"),
                        rs.getString("professional_group"),
                        rs.getString("level"),
                        rs.getString("description")
                );
                list.add(jobCat);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all job categories: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new job category in the database.
     * @param cat object JobCategory to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(JobCategory cat) {
        String sql = "INSERT INTO job_category (company_id, agreement, professional_group, level, description) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) { // Se ha añadido el 2º parámetro para que nos devuelva las keys

            pstmt.setLong(1, cat.getCompanyId());
            pstmt.setString(2, cat.getAgreement());
            pstmt.setString(3, cat.getProfessionalGroup());
            pstmt.setString(4, cat.getLevel());
            pstmt.setString(5, cat.getDescription());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        cat.setId(generatedId);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting job category: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete a job category by its ID.
     * @param id the category's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM job_category WHERE id = ?";
        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting job category with id " + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for a job category by its ID.
     * @param id the category's identifier
     * @return the JobCategory object if found, null otherwise
     */
    @Override
    public JobCategory searchById(Long id) {
        String sql = "SELECT id, company_id, agreement, professional_group, level, description FROM job_category WHERE id = ?";
        JobCategory jobCat = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    jobCat = new JobCategory(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getString("agreement"),
                            rs.getString("professional_group"),
                            rs.getString("level"),
                            rs.getString("description")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the job category with id " + id + " : " + e.getMessage());
        }
        return jobCat;
    }

    /**
     * Search job category by professional group.
     * @param profGroup professional group
     * @return the JobCategory object found or null
     */
    @Override
    public JobCategory searchByName(String profGroup) {
        String sql = "SELECT id, company_id, agreement, professional_group, level, description FROM job_category WHERE upper(professional_group) = ?";
        JobCategory jobCat = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {
            pstmt.setString(1, profGroup.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    jobCat = new JobCategory(
                            rs.getLong("id"),
                            rs.getLong("company_id"),
                            rs.getString("agreement"),
                            rs.getString("professional_group"),
                            rs.getString("level"),
                            rs.getString("description")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving the job category with professional group " + profGroup + " : " + e.getMessage());
        }
        return jobCat;
    }

    /**
     * Update an existing JobCategory data in the database.
     * @param jobCat object JobCategory to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(JobCategory jobCat) {
        String sql = "UPDATE job_category SET company_id = ?, agreement = ?, professional_group = ?, level = ?, description = ? WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, jobCat.getCompanyId());
            pstmt.setString(2, jobCat.getAgreement());
            pstmt.setString(3, jobCat.getProfessionalGroup());
            pstmt.setString(4, jobCat.getLevel());
            pstmt.setString(5, jobCat.getDescription());
            pstmt.setLong(6, jobCat.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating job category: " + e.getMessage());
            return false;
        }
    }
}