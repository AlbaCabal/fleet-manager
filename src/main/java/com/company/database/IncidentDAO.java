package com.company.database;

import com.company.model.Incident;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class IncidentDAO implements GenericDAO<Incident, Integer> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all incidents stored in the database.
     * @return a list of Incident objects
     */
    @Override
    public ArrayList<Incident> getAll() {
        ArrayList<Incident> list = new ArrayList<>();
        String sql = "SELECT id, vehicle_license_plate, type, cost, description, start_date, end_date, " +
                "expected_end_date FROM incident";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                LocalDate fStart = null;
                if (rs.getDate(6) != null) {
                    fStart = rs.getDate(6).toLocalDate();
                }
                LocalDate fEnd = null;
                if (rs.getDate(7) != null) {
                    fEnd = rs.getDate(7).toLocalDate();
                }
                LocalDate fEndExpected = null;
                if (rs.getDate(8) != null) {
                    fEndExpected = rs.getDate(8).toLocalDate();
                }
                Incident v = new Incident(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getBigDecimal(4),
                        rs.getString(5),
                        fStart,
                        fEnd,
                        fEndExpected
                );
                list.add(v);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all incidents: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new incident in the database.
     * @param incident object Incident to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(Incident incident) {
        String sql = "INSERT INTO incident (vehicle_license_plate, type, cost, description, start_date, end_date, " +
                "expected_end_date) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, incident.getVehicleLicensePlate());
            pstmt.setString(2, incident.getType());
            pstmt.setBigDecimal(3, incident.getCost());
            pstmt.setString(4, incident.getDescription());

            if (incident.getStartDate() != null) {
                pstmt.setDate(5, Date.valueOf(incident.getStartDate()));
            } else {
                pstmt.setNull(5, Types.DATE);
            }

            if (incident.getEndDate() != null) {
                pstmt.setDate(6, Date.valueOf(incident.getEndDate()));
            } else {
                pstmt.setNull(6, Types.DATE);
            }

            if (incident.getExpectedEndDate() != null) {
                pstmt.setDate(7, Date.valueOf(incident.getExpectedEndDate()));
            } else {
                pstmt.setNull(7, Types.DATE);
            }

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        incident.setId(generatedId);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting incident: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete an incident by its ID.
     * @param id the incident's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM incident WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting the incident with id " + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for an incident by its ID.
     * @param id the incident's identifier
     * @return the Incident object if found, null otherwise
     */
    @Override
    public Incident searchById(Integer id) {
        String sql = "SELECT id, vehicle_license_plate, type, cost, description, start_date, end_date, " +
                "expected_end_date FROM incident WHERE id = ?";
        Incident incident = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    LocalDate fStart = null;
                    if (rs.getDate(6) != null) {
                        fStart = rs.getDate(6).toLocalDate();
                    }
                    LocalDate fEnd = null;
                    if (rs.getDate(7) != null) {
                        fEnd = rs.getDate(7).toLocalDate();
                    }
                    LocalDate fEndExpected = null;
                    if (rs.getDate(8) != null) {
                        fEndExpected = rs.getDate(8).toLocalDate();
                    }
                    incident = new Incident(
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getBigDecimal(4),
                            rs.getString(5),
                            fStart,
                            fEnd,
                            fEndExpected
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the incident with id " + id + " : " + e.getMessage());
        }
        return incident;
    }

    /**
     * Search incident by its license plate.
     * @param licensePlate vehicle's license plate
     * @return the Incident object found or null
     */
    @Override
    public Incident searchByName(String licensePlate) {
        String sql = "SELECT id, vehicle_license_plate, type, cost, description, start_date, end_date, " +
                "expected_end_date FROM incident WHERE upper(vehicle_license_plate) = ?";
        Incident incident = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, licensePlate.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    LocalDate fStart = null;
                    if (rs.getDate(6) != null) {
                        fStart = rs.getDate(6).toLocalDate();
                    }
                    LocalDate fEnd = null;
                    if (rs.getDate(7) != null) {
                        fEnd = rs.getDate(7).toLocalDate();
                    }
                    LocalDate fEndExpected = null;
                    if (rs.getDate(8) != null) {
                        fEndExpected = rs.getDate(8).toLocalDate();
                    }
                    incident = new Incident(
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getBigDecimal(4),
                            rs.getString(5),
                            fStart,
                            fEnd,
                            fEndExpected
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving the vehicle with licensePlate " + licensePlate + " : " + e.getMessage());
        }
        return incident;
    }

    /**
     * Update an existing incident data in the database.
     * @param incident object Incident to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(Incident incident) {
        String sql = "UPDATE incident SET start_date=?, end_date=?, expected_end_date=?, cost=?, description=? WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {


            pstmt.setBigDecimal(4, incident.getCost());
            pstmt.setString(5, incident.getDescription());
            pstmt.setLong(6, incident.getId());

            if (incident.getStartDate() != null) {
                pstmt.setDate(1, Date.valueOf(incident.getStartDate()));
            } else {
                pstmt.setNull(1, Types.DATE);
            }

            if (incident.getEndDate() != null) {
                pstmt.setDate(2, Date.valueOf(incident.getEndDate()));
            } else {
                pstmt.setNull(2, Types.DATE);
            }

            if (incident.getExpectedEndDate() != null) {
                pstmt.setDate(3, Date.valueOf(incident.getExpectedEndDate()));
            } else {
                pstmt.setNull(3, Types.DATE);
            }

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating the incident: " + e.getMessage());
            return false;
        }
    }
}
