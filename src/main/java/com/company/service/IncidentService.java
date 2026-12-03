package com.company.service;

import com.company.database.IncidentDAO;
import com.company.database.NotificationDAO;
import com.company.model.Incident;
import com.company.model.Notification;
import com.company.model.Reservation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IncidentService {

    private static final List<String> TYPES = List.of("Breakdown", "Maintenance", "Other");

    private final IncidentDAO incidentDAO;
    private final NotificationDAO notificationDAO;
    private final VehicleService vehicleService;
    private final ReservationService reservationService;

    public IncidentService() {
        this(new IncidentDAO(), new NotificationDAO(), new VehicleService(), new ReservationService());
    }

    public IncidentService(IncidentDAO incidentDAO, NotificationDAO notificationDAO,
                           VehicleService vehicleService, ReservationService reservationService) {
        this.incidentDAO = incidentDAO;
        this.notificationDAO = notificationDAO;
        this.vehicleService = vehicleService;
        this.reservationService = reservationService;
    }

    /**
     * Create incident. Validates the data and delegates the insertion to the DAO.
     * <p>
     * If the incident is open (no end date) the vehicle is taken out of service, the pending or
     * active reservations that overlap the incident are cancelled and their owners are notified.
     * An incident that is created already closed is just a historical record: nothing else changes.
     * @param incident object Incident
     * @return null if everything went well, otherwise an error message
     */
    public String createIncident(Incident incident) {
        if (incident != null && incident.getVehicleLicensePlate() != null) {
            incident.setVehicleLicensePlate(incident.getVehicleLicensePlate().trim().toUpperCase());
        }
        String validation = validateIncident(incident);
        if (validation != null) {
            return validation;
        }
        if (!incidentDAO.insert(incident)) {
            return "Error creating incident.";
        }
        if (incident.getEndDate() == null) {
            vehicleService.markOutOfService(incident.getVehicleLicensePlate());
            handleAffectedReservations(incident);
        }
        return null;
    }

    /**
     * Close an incident: stores the end date and releases the vehicle.
     * @return null if everything went well, otherwise an error message
     */
    public String closeIncident(int id, LocalDate endDate) {
        Incident incident = incidentDAO.searchById(id);
        if (incident == null) {
            return "The incident does not exist.";
        }
        if (endDate == null) {
            return "The end date is required to close an incident.";
        }
        if (endDate.isBefore(incident.getStartDate())) {
            return "The end date cannot be earlier than the start date.";
        }
        incident.setEndDate(endDate);
        if (!incidentDAO.update(incident)) {
            return "Error closing the incident.";
        }
        releaseVehicle(incident);
        return null;
    }

    /**
     * Update incident. If the incident was open and now has an end date, it is closed
     * (so the vehicle does not stay "Out of Service" forever).
     * @return null if everything went well, otherwise an error message
     */
    public String updateIncident(Incident incident) {
        String validation = validateIncident(incident);
        if (validation != null) {
            return validation;
        }
        Incident previous = incidentDAO.searchById(incident.getId());
        if (previous == null) {
            return "The incident does not exist.";
        }
        if (!incidentDAO.update(incident)) {
            return "Error updating the incident.";
        }
        if (previous.getEndDate() == null && incident.getEndDate() != null) {
            releaseVehicle(incident);
        }
        return null;
    }

    /**
     * Delete incident (its notifications are removed by the database).
     * Deleting an open incident releases the vehicle.
     * @return null if everything went well, otherwise an error message
     */
    public String deleteIncident(int id) {
        Incident incident = incidentDAO.searchById(id);
        if (incident == null) {
            return "The incident does not exist.";
        }
        if (!incidentDAO.delete(id)) {
            return "Error deleting the incident.";
        }
        if (incident.getEndDate() == null) {
            releaseVehicle(incident);
        }
        return null;
    }

    /**
     * Get all incidents.
     */
    public ArrayList<Incident> getAll() {
        return incidentDAO.getAll();
    }

    /**
     * Search by incident's ID.
     */
    public Incident searchById(int id) {
        if (id <= 0) {
            return null;
        }
        return incidentDAO.searchById(id);
    }

    /**
     * Search the (first) incident of a vehicle by its license plate.
     */
    public Incident searchByName(String licensePlate) {
        return incidentDAO.searchByName(licensePlate);
    }

    // =========================================================
    // AUXILIARY METHODS
    // =========================================================

    /**
     * Cancels the pending/active reservations affected by an open incident and notifies their owners.
     * The affected reservations are collected BEFORE cancelling them, because a cancelled
     * reservation no longer counts as affected.
     */
    private void handleAffectedReservations(Incident incident) {
        List<Reservation> affected = new ArrayList<>();
        for (Reservation reservation : reservationService.getAll()) {
            if (isReservationAffected(incident, reservation)) {
                affected.add(reservation);
            }
        }

        for (Reservation reservation : affected) {
            reservation.setStatus(ReservationService.CANCELLED);
            reservationService.updateReservation(reservation);

            notificationDAO.insert(new Notification(
                    0,
                    incident.getId(),
                    reservation.getEmployeeId(),
                    (int) reservation.getId(),
                    LocalDate.now(),
                    false,
                    "An incident has been reported involving the vehicle "
                            + incident.getVehicleLicensePlate()
                            + ". Your booking #" + reservation.getId() + " has been cancelled."
            ));
        }
    }

    /**
     * A reservation is affected by an incident when it is for the same vehicle, it is still
     * pending or active, and its dates overlap the incident period.
     */
    boolean isReservationAffected(Incident incident, Reservation reservation) {
        if (!reservation.getLicensePlate().equalsIgnoreCase(incident.getVehicleLicensePlate())) {
            return false;
        }
        if (!ReservationService.PENDING.equals(reservation.getStatus())
                && !ReservationService.ACTIVE.equals(reservation.getStatus())) {
            return false;
        }
        LocalDate startIncident = incident.getStartDate();
        LocalDate endIncident = incident.getEndDate() != null
                ? incident.getEndDate()
                : incident.getExpectedEndDate();
        if (endIncident == null) {
            endIncident = startIncident;
        }
        return !reservation.getStartDate().isAfter(endIncident) && !reservation.getEndDate().isBefore(startIncident);
    }

    /**
     * Puts the vehicle of a closed incident back in service, unless it still has another open
     * incident. It becomes "Reserved" if it has a booking today, "Available" otherwise.
     */
    private void releaseVehicle(Incident closed) {
        String plate = closed.getVehicleLicensePlate();
        for (Incident other : incidentDAO.getAll()) {
            if (other.getId() != closed.getId()
                    && other.getEndDate() == null
                    && other.getVehicleLicensePlate().equalsIgnoreCase(plate)) {
                return;
            }
        }
        if (hasReservationOn(plate, LocalDate.now())) {
            vehicleService.markReserved(plate);
        } else {
            vehicleService.markAvailable(plate);
        }
    }

    private boolean hasReservationOn(String licensePlate, LocalDate date) {
        for (Reservation reservation : reservationService.getAll()) {
            if (!reservation.getLicensePlate().equalsIgnoreCase(licensePlate)) {
                continue;
            }
            if (ReservationService.CANCELLED.equals(reservation.getStatus())
                    || ReservationService.COMPLETED.equals(reservation.getStatus())) {
                continue;
            }
            if (!reservation.getStartDate().isAfter(date) && !reservation.getEndDate().isBefore(date)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks that the required fields for an incident are correct.
     * @return null if everything is valid, or an error message if not.
     */
    private String validateIncident(Incident incident) {
        if (incident == null) {
            return "The incident can't be null.";
        }
        if (incident.getVehicleLicensePlate() == null || incident.getVehicleLicensePlate().isBlank()) {
            return "The license plate is required.";
        }
        if (!vehicleService.existsLicensePlate(incident.getVehicleLicensePlate())) {
            return "The vehicle doesn't exist.";
        }
        if (incident.getType() == null || !TYPES.contains(incident.getType())) {
            return "The incident type is invalid.";
        }
        if (incident.getStartDate() == null) {
            return "The start date is required.";
        }
        if (incident.getCost() != null && incident.getCost().signum() < 0) {
            return "The cost cannot be negative.";
        }
        if (incident.getEndDate() != null && incident.getEndDate().isBefore(incident.getStartDate())) {
            return "The end date cannot be earlier than the start date.";
        }
        if (incident.getExpectedEndDate() != null && incident.getExpectedEndDate().isBefore(incident.getStartDate())) {
            return "The expected end date cannot be earlier than the start date.";
        }
        return null;
    }
}
