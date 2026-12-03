package com.company.database;

import com.company.model.Notification;

import java.sql.*;
import java.util.ArrayList;

public class NotificationDAO implements GenericDAO<Notification, Integer> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all notifications stored in the database.
     * @return a list of Notification objects
     */
    @Override
    public ArrayList<Notification> getAll() {
        ArrayList<Notification> list = new ArrayList<>();
        String sql = "SELECT id, incident_id, employee_id, reservation_id, date, is_read, comment FROM notification";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Notification v = new Notification(
                        rs.getInt(1),
                        rs.getInt(2),
                        rs.getLong(3),
                        rs.getInt(4),
                        rs.getDate(5).toLocalDate(),
                        rs.getBoolean(6),
                        rs.getString(7)
                );
                list.add(v);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all notifications: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new notification in the database.
     * @param notification object Notification to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(Notification notification) {
        String sql = "INSERT INTO notification (incident_id, employee_id, reservation_id, date, is_read, comment) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, notification.getIdIncident());
            pstmt.setLong(2, notification.getEmployeeId());
            pstmt.setInt(3, notification.getReservationId());
            pstmt.setDate(4, Date.valueOf(notification.getDate()));
            pstmt.setBoolean(5, notification.isRead());
            pstmt.setString(6, notification.getComment());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        notification.setId(generatedId);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting notification: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete a notification by its ID.
     * @param id the notification's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM notification WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting notification with id " + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for a notification by its ID.
     * @param id the notification's identifier
     * @return the Notification object if found, null otherwise
     */
    @Override
    public Notification searchById(Integer id) {
        String sql = "SELECT id, incident_id, employee_id, reservation_id, date, is_read, comment FROM notification WHERE id =?";
        Notification Notification = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Notification = new Notification(
                            rs.getInt(1),
                            rs.getInt(2),
                            rs.getLong(3),
                            rs.getInt(4),
                            rs.getDate(5).toLocalDate(),
                            rs.getBoolean(6),
                            rs.getString(7)
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the notification with id " + id + " : " + e.getMessage());
        }
        return Notification;
    }

    /**
     * Search notification by comment.
     * @param comment notification's info
     * @return the Notification object found or null
     */
    @Override
    public Notification searchByName(String comment) {
        String sql = "SELECT id, incident_id, employee_id, reservation_id, date, is_read, comment" +
                " FROM notification WHERE upper(comment) = ?";
        Notification Notification = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, comment.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Notification = new Notification(
                            rs.getInt(1),
                            rs.getInt(2),
                            rs.getLong(3),
                            rs.getInt(4),
                            rs.getDate(5).toLocalDate(),
                            rs.getBoolean(6),
                            rs.getString(7)
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the notification with comment " + comment + " : " + e.getMessage());
        }
        return Notification;
    }

    /**
     * Update an existing notification data in the database.
     * @param notification object Notification to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(Notification notification) {
        String sql = "UPDATE notification SET comment=?, is_read=? WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, notification.getComment());
            pstmt.setBoolean(2, notification.isRead());
            pstmt.setLong(3, notification.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating notification: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Notification> getByEmployeeId(long employeeId) {
        ArrayList<Notification> list = new ArrayList<>();
        String sql = "SELECT id, incident_id, employee_id, reservation_id, date, is_read, comment FROM notification WHERE employee_id =?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {
            pstmt.setLong(1, employeeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Notification v = new Notification(
                            rs.getInt(1),
                            rs.getInt(2),
                            rs.getLong(3),
                            rs.getInt(4),
                            rs.getDate(5).toLocalDate(),
                            rs.getBoolean(6),
                            rs.getString(7)
                    );
                    list.add(v);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all notifications with employee id " + employeeId + ": " + e.getMessage());
        }
        return list;
    }
}
