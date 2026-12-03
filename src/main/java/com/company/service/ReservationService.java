package com.company.service;

import com.company.database.ReservationDAO;
import com.company.model.Reservation;
import com.company.model.Vehicle;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationService {

    public static final String PENDING = "Pending";
    public static final String ACTIVE = "Active";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";

    private static final List<String> STATUSES = List.of(PENDING, ACTIVE, COMPLETED, CANCELLED);

    private final ReservationDAO reservationDAO;
    private final VehicleService vehicleService;
    private final EmployeeService employeeService;

    public ReservationService() {
        this(new ReservationDAO(), new VehicleService(), new EmployeeService());
    }

    public ReservationService(ReservationDAO reservationDAO, VehicleService vehicleService,
                              EmployeeService employeeService) {
        this.reservationDAO = reservationDAO;
        this.vehicleService = vehicleService;
        this.employeeService = employeeService;
    }

    /**
     * Create reservation. Validates the data and delegates the insertion to the DAO.
     * @param reservation object Reservation
     * @return null if everything went well, otherwise an error message
     */
    public String createReservation(Reservation reservation) {
        String error = validateReservationData(reservation);
        if (error != null) {
            return error;
        }

        error = validateRangeDates(reservation.getStartDate(), reservation.getEndDate());
        if (error != null) {
            return error;
        }

        Vehicle vehicle = vehicleService.getByLicensePlate(reservation.getLicensePlate());
        if (VehicleService.OUT_OF_SERVICE.equals(vehicle.getAvailability())) {
            return "That vehicle is out of service.";
        }
        if (overlaps(reservation.getLicensePlate(), reservation.getStartDate(), reservation.getEndDate())) {
            return "That vehicle has already been booked for those dates.";
        }
        if (reservationDAO.insert(reservation)) {
            return null;
        }
        return "The booking could not be created.";
    }

    /**
     * Update reservation. Validates the data and delegates the update to the DAO.
     * Only the dates, status, kilometres and purpose are persisted.
     * @param reservation object Reservation
     * @return null if everything went well, otherwise an error message
     */
    public String updateReservation(Reservation reservation) {
        if (reservation == null) {
            return "The reservation cannot be void.";
        }
        Reservation exists = reservationDAO.searchById(reservation.getId());
        if (exists == null) {
            return "The booking does not exist.";
        }
        String error = validateReservationData(reservation);
        if (error != null) {
            return error;
        }
        error = validateOrderedDates(reservation.getStartDate(), reservation.getEndDate());
        if (error != null) {
            return error;
        }

        if (COMPLETED.equals(reservation.getStatus()) && reservation.getKilometersTraveled() <= 0) {
            return "The distance travelled must be greater than zero to complete the booking.";
        }

        if (overlaps(reservation.getLicensePlate(), reservation.getStartDate(), reservation.getEndDate(),
                reservation.getId())) {
            return "There is already a booking for that vehicle on those dates.";
        }
        if (reservationDAO.update(reservation)) {
            return null;
        }
        return "The booking could not be updated.";
    }

    /**
     * Delete reservation.
     * @param id of the reservation
     * @return null if everything went well, otherwise an error message
     */
    public String deleteReservation(long id) {
        Reservation reservation = reservationDAO.searchById(id);
        if (reservation == null) {
            return "The booking does not exist.";
        }
        if (reservationDAO.delete(id)) {
            return null;
        }
        return "The booking could not be deleted.";
    }

    /**
     * Retrieving all reservations.
     * @return a list with Reservation objects
     */
    public ArrayList<Reservation> getAll() {
        return reservationDAO.getAll();
    }

    /**
     * Get all vehicles available depending on the office and dates.
     * @param idOffice where the car is to be collected
     * @param startDate of the reservation
     * @param endDate of the reservation
     * @return the vehicles that can be booked; an empty list if the dates are not valid
     */
    public ArrayList<Vehicle> getByDatesOffice(long idOffice, LocalDate startDate, LocalDate endDate) {
        if (validateRangeDates(startDate, endDate) == null) {
            return reservationDAO.searchByOfficeDates(idOffice, startDate, endDate);
        }
        return new ArrayList<>();
    }

    /**
     * View all the bookings made by a single employee. Never returns null.
     */
    public ArrayList<Reservation> getReservationsByEmployeeId(long employeeId) {
        if (employeeId != 0 && employeeService.existsId(employeeId)) {
            return reservationDAO.getByEmployeeId(employeeId);
        }
        return new ArrayList<>();
    }

    // =========================================================
    // AUXILIARY METHODS (internal business logic)
    // =========================================================

    /**
     * Checks that the required fields of a reservation are correct.
     * @return null if everything is valid, or an error message if not.
     */
    private String validateReservationData(Reservation r) {
        if (r == null) return "The reservation cannot be void.";

        if (r.getLicensePlate() == null || !vehicleService.existsLicensePlate(r.getLicensePlate())) {
            return "The vehicle does not exist.";
        }
        if (!employeeService.existsId(r.getEmployeeId())) {
            return "The employee ID must exist.";
        }
        if (r.getKilometersTraveled() < 0) {
            return "The distance travelled must be greater than or equal to zero.";
        }
        if (r.getStatus() == null || !STATUSES.contains(r.getStatus())) {
            return "The status is invalid.";
        }
        return null;
    }

    /**
     * Validates the dates of a NEW booking: both present, not in the past, end not before start.
     */
    public String validateRangeDates(LocalDate startDate, LocalDate endDate) {
        String error = validateOrderedDates(startDate, endDate);
        if (error != null) {
            return error;
        }
        if (startDate.isBefore(LocalDate.now())) {
            return "The start date cannot be earlier than today.";
        }
        return null;
    }

    /**
     * Validates that both dates are present and the end is not before the start
     * (used when editing an existing booking, which may legitimately start in the past).
     */
    private String validateOrderedDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            return "The start date cannot be left blank.";
        }
        if (endDate == null) {
            return "The end date cannot be left blank.";
        }
        if (endDate.isBefore(startDate)) {
            return "The end date cannot be earlier than the start date.";
        }
        return null;
    }

    /**
     * Checks whether a reservation already exists for that number plate that overlaps
     * with the given range [start, end].
     * There is an overlap if: start_existing <= end_new AND end_existing >= start_new
     */
    public boolean overlaps(String licensePlate, LocalDate start, LocalDate end) {
        return overlaps(licensePlate, start, end, -1L);
    }

    /**
     * Same as {@link #overlaps(String, LocalDate, LocalDate)} but ignoring one reservation,
     * so a booking that is being edited does not clash with itself.
     */
    public boolean overlaps(String licensePlate, LocalDate start, LocalDate end, long excludedId) {
        for (Reservation r : reservationDAO.getAll()) {
            if (r.getId() == excludedId) continue;
            if (!r.getLicensePlate().equalsIgnoreCase(licensePlate)) continue;
            if (CANCELLED.equals(r.getStatus()) || COMPLETED.equals(r.getStatus())) continue;
            boolean overlapping = !r.getStartDate().isAfter(end) && !r.getEndDate().isBefore(start);
            if (overlapping) return true;
        }
        return false;
    }
}
