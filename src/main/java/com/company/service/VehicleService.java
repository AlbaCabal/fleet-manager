package com.company.service;

import com.company.database.VehicleDAO;
import com.company.model.Vehicle;

import java.util.ArrayList;
import java.util.List;

public class VehicleService {

    public static final String AVAILABLE = "Available";
    public static final String RESERVED = "Reserved";
    public static final String OUT_OF_SERVICE = "Out of Service";

    private static final List<String> FUEL_TYPES = List.of("Electric", "Hybrid", "Gasoline");
    private static final List<String> AVAILABILITY_STATUSES = List.of(AVAILABLE, RESERVED, OUT_OF_SERVICE);
    private static final List<String> TRANSMISSION_TYPES = List.of("Manual", "Automatic");

    /** Spanish plate: 4 digits + 3 consonants (no vowels, no Ñ, no Q). */
    private static final String LICENSE_PLATE_REGEX = "[0-9]{4}[B-DF-HJ-NPR-TV-Z]{3}";

    private final VehicleDAO vehicleDAO;

    public VehicleService() {
        this(new VehicleDAO());
    }

    public VehicleService(VehicleDAO vehicleDAO) {
        this.vehicleDAO = vehicleDAO;
    }

    /**
     * Create vehicle. Validates the data and delegates the insertion to the DAO.
     * @param vehicle object Vehicle
     * @return null if everything went well, otherwise an error message
     */
    public String createVehicle(Vehicle vehicle) {
        normalize(vehicle);
        String validation = validateVehicleData(vehicle);
        if (validation != null) return validation;

        if (existsLicensePlate(vehicle.getLicensePlate())) {
            return "A vehicle with the number plate " + vehicle.getLicensePlate() + " already exists.";
        }

        boolean ok = vehicleDAO.insert(vehicle);
        return ok ? null : "Error saving the vehicle to the database.";
    }

    /**
     * Update vehicle. Validates the data and delegates the update to the DAO.
     * @param vehicle object Vehicle
     * @return null if everything went well, otherwise an error message
     */
    public String updateVehicle(Vehicle vehicle) {
        normalize(vehicle);
        String validation = validateVehicleData(vehicle);
        if (validation != null) return validation;

        if (!existsLicensePlate(vehicle.getLicensePlate())) {
            return "There is no vehicle with the number plate " + vehicle.getLicensePlate() + ".";
        }

        boolean ok = vehicleDAO.update(vehicle);
        return ok ? null : "Error updating the vehicle.";
    }

    /**
     * Delete vehicle.
     * @param licensePlate of the vehicle
     * @return null if everything went well, otherwise an error message
     */
    public String deleteVehicle(String licensePlate) {
        if (licensePlate == null || licensePlate.isBlank()) {
            return "The licence plate cannot be left blank.";
        }

        String plate = normalizePlate(licensePlate);
        if (!existsLicensePlate(plate)) {
            return "There is no vehicle with the number plate " + plate + ".";
        }

        boolean ok = vehicleDAO.delete(plate);
        return ok ? null
                : "The vehicle could not be deleted. It probably has reservations or incidents linked to it.";
    }

    /**
     * Retrieving all vehicles.
     * @return a list with Vehicle objects
     */
    public ArrayList<Vehicle> getAll() {
        return vehicleDAO.getAll();
    }

    /**
     * Check which vehicles are available.
     * @return a list of vehicles
     */
    public ArrayList<Vehicle> getAvailable() {
        ArrayList<Vehicle> available = new ArrayList<>();
        for (Vehicle v : vehicleDAO.getAll()) {
            if (isAvailable(v)) {
                available.add(v);
            }
        }
        return available;
    }

    /**
     * Search vehicle by license plate.
     * @param licensePlate of the vehicle
     * @return the vehicle, or null if the plate is blank or does not exist
     */
    public Vehicle getByLicensePlate(String licensePlate) {
        if (licensePlate == null || licensePlate.isBlank()) return null;
        return vehicleDAO.searchById(normalizePlate(licensePlate));
    }

    /**
     * Get cars parked at a specific office.
     * @return a list of Vehicle objects
     */
    public ArrayList<Vehicle> getByOffice(long officeId) {
        if (officeId <= 0) return new ArrayList<>();
        return vehicleDAO.searchByOffice(officeId);
    }

    /**
     * Marks the vehicle as "Out of Service" (called when an incident is opened).
     * A vehicle that is currently "Reserved" is taken out of service too.
     * @param licensePlate of the vehicle
     * @return message showing the outcome of the operation
     */
    public String markOutOfService(String licensePlate) {
        Vehicle vehicle = vehicleDAO.searchById(normalizePlate(licensePlate));
        if (vehicle == null) {
            return "There is no vehicle with the number plate " + licensePlate + ".";
        }
        if (OUT_OF_SERVICE.equals(vehicle.getAvailability())) {
            return "The vehicle " + licensePlate + " was already out of service.";
        }

        vehicle.setAvailability(OUT_OF_SERVICE);
        boolean ok = vehicleDAO.update(vehicle);
        return ok ? "Vehicle marked as out of service." : "Error updating availability.";
    }

    public String markReserved(String licensePlate) {
        Vehicle vehicle = vehicleDAO.searchById(normalizePlate(licensePlate));
        if (vehicle == null) {
            return "There is no vehicle with the number plate " + licensePlate + ".";
        }

        vehicle.setAvailability(RESERVED);
        boolean ok = vehicleDAO.update(vehicle);
        return ok ? "Vehicle marked as reserved." : "Error updating availability.";
    }

    /**
     * Sets the vehicle back to "Available" (when an incident is closed).
     */
    public String markAvailable(String licensePlate) {
        Vehicle vehicle = vehicleDAO.searchById(normalizePlate(licensePlate));
        if (vehicle == null) {
            return "There is no vehicle with the number plate " + licensePlate + ".";
        }
        if (isAvailable(vehicle)) {
            return "The vehicle " + licensePlate + " was already available.";
        }

        vehicle.setAvailability(AVAILABLE);
        boolean ok = vehicleDAO.update(vehicle);
        return ok ? "Vehicle marked as available." : "Error updating availability.";
    }

    // =========================================================
    // AUXILIARY METHODS
    // =========================================================

    /**
     * Validates that the required fields for a vehicle are correct.
     * @param v object Vehicle
     * @return null if everything is valid, or an error message if not.
     */
    private String validateVehicleData(Vehicle v) {
        if (v == null) return "The vehicle cannot be null.";

        if (!isLicensePlateValid(v.getLicensePlate())) {
            return "The number plate must be valid (4 digits followed by 3 consonants, e.g. 1234BCD).";
        }
        if (v.getModel() == null || v.getModel().isBlank()) {
            return "The model cannot be empty.";
        }
        if (v.getKilometers() < 0) {
            return "The kilometres cannot be negative.";
        }
        if (v.getSeats() <= 0) {
            return "The number of seats must be greater than zero.";
        }
        if (v.getOfficeId() <= 0) {
            return "The office is not valid.";
        }
        if (!isAvailableValid(v.getAvailability())) {
            return "The availability status is invalid.";
        }
        if (!isTransmissionTypeValid(v.getTransmissionType())) {
            return "The transmission type is invalid.";
        }
        if (!isFuelTypeValid(v.getFuelType())) {
            return "The fuel type is invalid.";
        }
        return null;
    }

    public boolean isFuelTypeValid(String fuelType) {
        return FUEL_TYPES.contains(fuelType);
    }

    public boolean isAvailableValid(String availability) {
        return AVAILABILITY_STATUSES.contains(availability);
    }

    public boolean isTransmissionTypeValid(String transmissionType) {
        return TRANSMISSION_TYPES.contains(transmissionType);
    }

    public boolean isLicensePlateValid(String licensePlate) {
        return licensePlate != null && licensePlate.matches(LICENSE_PLATE_REGEX);
    }

    /**
     * Check whether a vehicle with that number plate already exists in the database.
     */
    public boolean existsLicensePlate(String licensePlate) {
        if (licensePlate == null || licensePlate.isBlank()) {
            return false;
        }
        return vehicleDAO.searchById(normalizePlate(licensePlate)) != null;
    }

    /**
     * Check whether a vehicle is available based on its availability field.
     */
    private boolean isAvailable(Vehicle v) {
        return AVAILABLE.equalsIgnoreCase(v.getAvailability());
    }

    private static String normalizePlate(String licensePlate) {
        return licensePlate == null ? null : licensePlate.trim().toUpperCase();
    }

    private static void normalize(Vehicle vehicle) {
        if (vehicle != null && vehicle.getLicensePlate() != null) {
            vehicle.setLicensePlate(normalizePlate(vehicle.getLicensePlate()));
        }
    }
}
