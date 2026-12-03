package com.company.database;

import com.company.model.JobPosition;

import java.sql.*;
import java.util.ArrayList;

public class JobPositionDAO implements GenericDAO<JobPosition, Long> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all job positions stored in the database.
     * @return a list of JobPosition objects
     */
    @Override
    public ArrayList<JobPosition> getAll() {
        ArrayList<JobPosition> list = new ArrayList<>();
        String sql = "SELECT id, office_id, department_id, job_category_reference, " +
                "name, job_description, work_schedule, work_mode, active FROM job_position";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                JobPosition jobPosition = new JobPosition(
                        rs.getLong("id"),
                        rs.getLong("office_id"),
                        rs.getBoolean("active"),
                        rs.getString("work_mode"),
                        rs.getString("work_schedule"),
                        rs.getString("job_description"),
                        rs.getString("name"),
                        rs.getLong("job_category_reference"),
                        rs.getLong("department_id")
                );
                list.add(jobPosition);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all job positions: " + e.getMessage());
        }
        return list;
    }
    
    
    /**
     * Insert new job posotion in the database.
     * @param jobPosition object JobPosition to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(JobPosition jobPosition) {
        String sql = "INSERT INTO job_position (office_id, department_id, job_category_reference, " +
                "name, job_description, work_schedule, work_mode, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, jobPosition.getOfficeId());
            pstmt.setLong(2, jobPosition.getDepartmentId());
            pstmt.setLong(3, jobPosition.getJobCategoryReference());
            pstmt.setString(4, jobPosition.getName());
            pstmt.setString(5, jobPosition.getJobDescription());
            pstmt.setString(6, jobPosition.getWorkSchedule());
            pstmt.setString(7, jobPosition.getWorkMode());
            pstmt.setBoolean(8, jobPosition.isActive());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        jobPosition.setId(rs.getLong(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting job position: " + e.getMessage());
        }
        return false;
    }


    /**
     * Delete a job position by its ID.
     * @param id the position's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM job_position WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting job position with id " + id + " : " + e.getMessage());
            return false;
        }
    }


    /**
     * Searches for a job position by its ID.
     * @param id the position's identifier
     * @return the JobPosition object if found, null otherwise
     */
    @Override
    public JobPosition searchById(Long id) {
        String sql = "SELECT id, office_id, department_id, job_category_reference, " +
                "name, job_description, work_schedule, work_mode, active FROM job_position WHERE id = ?";
        JobPosition jobPosition = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    jobPosition = new JobPosition(
                            rs.getLong("id"),
                            rs.getLong("office_id"),
                            rs.getBoolean("active"),
                            rs.getString("work_mode"),
                            rs.getString("work_schedule"),
                            rs.getString("job_description"),
                            rs.getString("name"),
                            rs.getLong("job_category_reference"),
                            rs.getLong("department_id")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the job position with id " + id + " : " + e.getMessage());
        }
        return jobPosition;
    }

    /**
     * Search job position by professional group.
     * @param name job position's name
     * @return the JobPosition object found or null
     */
    @Override
    public JobPosition searchByName(String name) {
        String sql = "SELECT id, office_id, department_id, job_category_reference, " +
                "name, job_description, work_schedule, work_mode, active FROM job_position WHERE upper(name) = ?";
        JobPosition jobPosition = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, name.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    jobPosition = new JobPosition(
                            rs.getLong("id"),
                            rs.getLong("office_id"),
                            rs.getBoolean("active"),
                            rs.getString("work_mode"),
                            rs.getString("work_schedule"),
                            rs.getString("job_description"),
                            rs.getString("name"),
                            rs.getLong("job_category_reference"),
                            rs.getLong("department_id")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the job category with name " + name + " : " + e.getMessage());
        }
        return jobPosition;
    }

    /**
     * Update an existing JobPosition data in the database.
     * @param jobPosition object JobPosition to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(JobPosition jobPosition) {
        String sql = "UPDATE job_position SET office_id = ?, department_id = ?, job_category_reference = ?, " +
                "name = ?, job_description = ?, work_schedule = ?, work_mode = ?, active = ? WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, jobPosition.getOfficeId());
            pstmt.setLong(2, jobPosition.getDepartmentId());
            pstmt.setLong(3, jobPosition.getJobCategoryReference());
            pstmt.setString(4, jobPosition.getName());
            pstmt.setString(5, jobPosition.getJobDescription());
            pstmt.setString(6, jobPosition.getWorkSchedule());
            pstmt.setString(7, jobPosition.getWorkMode());
            pstmt.setBoolean(8, jobPosition.isActive());
            pstmt.setLong(9, jobPosition.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating job position: " + e.getMessage());
            return false;
        }
    }
}