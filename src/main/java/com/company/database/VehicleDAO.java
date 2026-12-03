package com.company.database;

import com.company.model.Vehicle;

import java.sql.*;
import java.util.ArrayList;

public class VehicleDAO implements GenericDAO<Vehicle, String> {

    /**
     * Returns a valid connection. Asked on every operation (instead of being kept in a field)
     * so a connection that the server has dropped is transparently re-opened.
     */
    private Connection con() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get all vehicles stored in the database.
     * @return a list of Vehicle objects
     */
    @Override
    public ArrayList<Vehicle> getAll() {
        ArrayList<Vehicle> list = new ArrayList<>();
        String sql = "SELECT license_plate, model, kilometers, seats, fuel_type, availability, " +
                "transmission_type, office_id FROM vehicle";

        try (PreparedStatement pstmt = con().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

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
        } catch (SQLException e) {
            System.err.println("Error retrieving all vehicles: " + e.getMessage());
        }
        return list;
    }

    /**
     * Insert new vehicle in the database.
     * @param vehicle object Vehicle to insert
     * @return true if the insertion was successful, false otherwise
     */
    @Override
    public boolean insert(Vehicle vehicle) {
        String sql = "INSERT INTO vehicle (license_plate, model, kilometers, seats, fuel_type, availability, transmission_type, office_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, vehicle.getLicensePlate());
            pstmt.setString(2, vehicle.getModel());
            pstmt.setInt(3, vehicle.getKilometers());
            pstmt.setInt(4, vehicle.getSeats());
            pstmt.setString(5, vehicle.getFuelType());
            pstmt.setString(6, vehicle.getAvailability());
            pstmt.setString(7, vehicle.getTransmissionType());
            pstmt.setLong(8, vehicle.getOfficeId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error inserting vehicle: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete a vehicle by its license plate.
     * @param license_plate the vehicle's identifier
     * @return true if deleted successfully, false otherwise
     */
    @Override
    public boolean delete(String license_plate) {
        String sql = "DELETE FROM vehicle WHERE license_plate = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, license_plate);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting vehicle with license plate " + license_plate + " : " + e.getMessage());
            return false;
        }
    }

    /**
     * Searches for a vehicle by its license plate.
     * @param license_plate the vehicle's identifier
     * @return the Vehicle object if found, null otherwise
     */
    @Override
    public Vehicle searchById(String license_plate) {
        String sql = "SELECT license_plate, model, kilometers, seats, fuel_type, availability, " +
                "transmission_type, office_id FROM vehicle WHERE license_plate = ?";
        Vehicle vehicle = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, license_plate);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    vehicle = new Vehicle(
                            rs.getString(1),
                            rs.getString(2),
                            rs.getInt(3),
                            rs.getInt(4),
                            rs.getString(5),
                            rs.getString(6),
                            rs.getString(7),
                            rs.getLong(8)
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving vehicle with license plate " + license_plate + " : " + e.getMessage());
        }
        return vehicle;
    }

    /**
     * Searches for a vehicle by its license plate.
     * @param license_plate the vehicle's identifier
     * @return the Vehicle object if found, null otherwise
     */
    @Override
    public Vehicle searchByName(String license_plate) {
        String sql = "SELECT license_plate, model, kilometers, seats, fuel_type, availability, " +
                "transmission_type, office_id FROM vehicle WHERE upper(license_plate) = ?";
        Vehicle vehicle = null;

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, license_plate.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    vehicle = new Vehicle(
                            rs.getString(1),
                            rs.getString(2),
                            rs.getInt(3),
                            rs.getInt(4),
                            rs.getString(5),
                            rs.getString(6),
                            rs.getString(7),
                            rs.getLong(8)
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving vehicle with license plate " + license_plate + " : " + e.getMessage());
        }
        return vehicle;
    }

    /**
     * Update an existing Vehicle data in the database.
     * @param vehicle object Vehicle to be updated
     * @return true if successful update, false if not
     */
    @Override
    public boolean update(Vehicle vehicle) {
        String sql = "UPDATE vehicle SET model = ?, kilometers = ?, seats = ?, fuel_type = ?, " +
                "availability = ?, transmission_type = ?, office_id = ? WHERE license_plate = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setString(1, vehicle.getModel());
            pstmt.setInt(2, vehicle.getKilometers());
            pstmt.setInt(3, vehicle.getSeats());
            pstmt.setString(4, vehicle.getFuelType());
            pstmt.setString(5, vehicle.getAvailability());
            pstmt.setString(6, vehicle.getTransmissionType());
            pstmt.setLong(7, vehicle.getOfficeId());
            pstmt.setString(8, vehicle.getLicensePlate());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating vehicle: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update an existing Vehicle data in the database.
     * @param officeId object Vehicle to be updated
     * @return true if successful update, false if not
     */
    /**
     * Search for a vehicle by the office ID where it is located
     * @param officeId office ID
     * @return a list of Vehicle objects
     */
    public ArrayList<Vehicle> searchByOffice(long officeId) {
        ArrayList<Vehicle> list = new ArrayList<>();
        String sql = "SELECT license_plate, model, kilometers, seats, fuel_type, availability, " +
                "transmission_type, office_id FROM vehicle WHERE office_id = ?";

        try (PreparedStatement pstmt = con().prepareStatement(sql)) {

            pstmt.setLong(1, officeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Vehicle vehicle = new Vehicle(
                            rs.getString(1),
                            rs.getString(2),
                            rs.getInt(3),
                            rs.getInt(4),
                            rs.getString(5),
                            rs.getString(6),
                            rs.getString(7),
                            rs.getLong(8)
                    );
                    list.add(vehicle);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving vehicles located in the office " + officeId + " : " + e.getMessage());
        }
        return list;
    }
}
