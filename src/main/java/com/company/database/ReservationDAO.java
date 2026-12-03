package com.company.database;

import com.company.model.Reservation;
import com.company.model.Vehicle;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ReservationDAO implements GenericDAO<Reservation, Long> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all reservations stored in the database.
     * @return a list of Reservation objects
     */
    @Override
    public ArrayList<Reservation> getAll() {
        ArrayList<Reservation> list = new ArrayList<>();
        String sql = "SELECT id, vehicle_license_plate, employee_id, start_date, end_date, " +
                "distance_traveled, purpose, status FROM reservation";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Reservation v = new Reservation(
                        rs.getLong(1),
                        rs.getString(2),
                        rs.getLong(3),
                        rs.getDate(4).toLocalDate(),
                        rs.getDate(5).toLocalDate(),
                        rs.getInt(6),
                        rs.getString(7),
                        rs.getString(8)
                );
                list.add(v);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all reservations: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new reservation in the database.
     * @param reservation object Reservation to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(Reservation reservation) {
        String sql = "INSERT INTO reservation (vehicle_license_plate, employee_id, start_date, end_date, distance_traveled, purpose, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, reservation.getLicensePlate());
            pstmt.setLong(2, reservation.getEmployeeId());
            pstmt.setDate(3, Date.valueOf(reservation.getStartDate()));
            pstmt.setDate(4, Date.valueOf(reservation.getEndDate()));
            pstmt.setInt(5, reservation.getKilometersTraveled());
            pstmt.setString(6, reservation.getPurpose());
            pstmt.setString(7, reservation.getStatus());

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        reservation.setId(generatedId);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting reservation: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete a reservation by its ID.
     * @param id the Reservation's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM reservation WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting reservation with id " + id + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for a reservation by its ID.
     * @param id the reservation's identifier
     * @return the Reservation object if found, null otherwise
     */
    @Override
    public Reservation searchById(Long id) {
        String sql = "SELECT id, vehicle_license_plate, employee_id, start_date, end_date, " +
                "distance_traveled, purpose, status FROM reservation WHERE id = ?";
        Reservation reservation = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    reservation = new Reservation(
                            rs.getLong(1),
                            rs.getString(2),
                            rs.getLong(3),
                            rs.getDate(4).toLocalDate(),
                            rs.getDate(5).toLocalDate(),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getString(8)
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving reservation with id " + id + " : " + e.getMessage());
        }
        return reservation;
    }

    /**
     * Search reservation by car's license plate.
     * @param licensePlate of the car
     * @return the Reservation object found or null
     */
    @Override
    public Reservation searchByName(String licensePlate) {
        String sql = "SELECT id, vehicle_license_plate, employee_id, start_date, end_date, " +
                "distance_traveled, purpose, status FROM reservation WHERE upper(vehicle_license_plate) = ?";
        Reservation reservation = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, licensePlate.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    reservation = new Reservation(
                            rs.getLong(1),
                            rs.getString(2),
                            rs.getLong(3),
                            rs.getDate(4).toLocalDate(),
                            rs.getDate(5).toLocalDate(),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getString(8)
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving reservation with license plate " + licensePlate + " : " + e.getMessage());
        }
        return reservation;
    }

    /**
     * Update an existing Reservation data in the database.
     * @param reservation object Reservation to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(Reservation reservation) {
        String sql = "UPDATE reservation SET start_date=?, end_date=?, status=?, distance_traveled=?, purpose=? WHERE id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(reservation.getStartDate()));
            pstmt.setDate(2, Date.valueOf(reservation.getEndDate()));
            pstmt.setString(3, reservation.getStatus());
            pstmt.setInt(4, reservation.getKilometersTraveled());
            pstmt.setString(5, reservation.getPurpose());
            pstmt.setLong(6, reservation.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reservation: " + e.getMessage());
            return false;
        }
    }


    /**
     * Search for vehicles available to book
     * @param idOffice from where the vehicle is to be collected
     * @param startDate of the reservation
     * @param endDate of the reservation
     * @return a list of Vehicle objects that are available
     */
    public ArrayList<Vehicle> searchByOfficeDates(long idOffice, LocalDate startDate, LocalDate endDate) {
        ArrayList<Vehicle> list = new ArrayList<>();
        String sql = "SELECT v.license_plate, v.model, v.kilometers, v.seats, v.fuel_type, v.availability, " +
                "v.transmission_type, v.office_id FROM vehicle v WHERE v.office_id = ? AND v.availability = ? AND " +
                "v.license_plate NOT IN (SELECT r.vehicle_license_plate FROM reservation r " +
                "WHERE r.status NOT IN ('Cancelled','Completed') AND r.start_date <= ? AND r.end_date >= ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {
            pstmt.setLong(1, idOffice);
            pstmt.setString(2, "Available");
            pstmt.setDate(3, Date.valueOf(endDate));
            pstmt.setDate(4, Date.valueOf(startDate));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Vehicle v = new Vehicle(
                            rs.getString(1),
                            rs.getString(2),
                            rs.getInt(3),
                            rs.getInt(4),
                            rs.getString(5),
                            rs.getString(6),
                            rs.getString(7),
                            rs.getLong(8)
                    );
                    list.add(v);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving available vehicles for reservation: " + e.getMessage());
        }
        return list;
    }


    /**
     * Retrieve all the reservations made by a specific employee using their employee ID.
     * @param employeeId for which you wish to retrieve the reservations
     * @return a list of Reservation objects
     */
    public ArrayList<Reservation> getByEmployeeId(Long employeeId) {
        String sql = "SELECT id, vehicle_license_plate, employee_id, start_date, end_date, " +
                "distance_traveled, purpose, status FROM reservation WHERE employee_id = ?";
        ArrayList<Reservation> list = new ArrayList<>();
        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, employeeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Reservation reservation = new Reservation(
                            rs.getLong(1),
                            rs.getString(2),
                            rs.getLong(3),
                            rs.getDate(4).toLocalDate(),
                            rs.getDate(5).toLocalDate(),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getString(8)
                    );
                    list.add(reservation);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all reservations made by employee " + employeeId + " : " + e.getMessage());
        }
        return list;
    }
}
