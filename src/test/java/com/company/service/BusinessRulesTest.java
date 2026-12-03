package com.company.service;

import com.company.model.Incident;
import com.company.model.Reservation;
import com.company.model.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests of the business rules; they use in-memory DAOs and need no database. */
class BusinessRulesTest {

    private static final String PLATE = "1234BCD";
    private final LocalDate today = LocalDate.now();

    private FakeDaos.Vehicles vehicles;
    private FakeDaos.Reservations reservations;
    private FakeDaos.Incidents incidents;
    private FakeDaos.Notifications notifications;
    private VehicleService vehicleService;
    private ReservationService reservationService;
    private IncidentService incidentService;

    @BeforeEach
    void setUp() {
        vehicles = new FakeDaos.Vehicles();
        reservations = new FakeDaos.Reservations();
        incidents = new FakeDaos.Incidents();
        notifications = new FakeDaos.Notifications();
        vehicleService = new VehicleService(vehicles);
        EmployeeService employeeService = new EmployeeService(new FakeDaos.Employees(), null, null);
        reservationService = new ReservationService(reservations, vehicleService, employeeService);
        incidentService = new IncidentService(incidents, notifications, vehicleService, reservationService);
        vehicles.data.add(FakeDaos.vehicle(PLATE, "Available"));
    }

    private Incident openIncident() {
        return new Incident(0, PLATE, "Breakdown", BigDecimal.TEN, "Engine", today, null, today.plusDays(10));
    }

    // ---- incidents
    @Test
    void openIncidentCancelsOverlappingReservationsAndNotifiesTheirOwners() {
        reservations.insert(FakeDaos.reservation(PLATE, today.plusDays(2), today.plusDays(4), "Pending"));
        reservations.insert(FakeDaos.reservation(PLATE, today.plusDays(30), today.plusDays(31), "Pending"));

        assertNull(incidentService.createIncident(openIncident()));

        assertEquals("Cancelled", reservations.data.get(0).getStatus());
        assertEquals("Pending", reservations.data.get(1).getStatus(), "a later reservation is not affected");
        assertEquals(1, notifications.data.size());
        assertEquals((int) reservations.data.get(0).getId(), notifications.data.get(0).getReservationId());
        assertEquals("Out of Service", vehicles.data.get(0).getAvailability());
    }

    @Test
    void openIncidentTakesAReservedVehicleOutOfService() {
        vehicles.data.get(0).setAvailability("Reserved");
        assertNull(incidentService.createIncident(openIncident()));
        assertEquals("Out of Service", vehicles.data.get(0).getAvailability());
    }

    @Test
    void closingTheIncidentThroughUpdateReleasesTheVehicle() {
        Incident incident = openIncident();
        incidentService.createIncident(incident);

        Incident closed = new Incident(incident.getId(), PLATE, "Breakdown", BigDecimal.TEN, "Engine",
                today, today.plusDays(1), today.plusDays(10));
        assertNull(incidentService.updateIncident(closed));

        assertEquals("Available", vehicles.data.get(0).getAvailability());
    }

    @Test
    void incidentValidation() {
        Incident incident = openIncident();
        incident.setType(null);
        assertEquals("The incident type is invalid.", incidentService.createIncident(incident));

        incident = openIncident();
        incident.setEndDate(today.minusDays(1));
        assertEquals("The end date cannot be earlier than the start date.", incidentService.createIncident(incident));

        incident = openIncident();
        incident.setCost(BigDecimal.valueOf(-1));
        assertEquals("The cost cannot be negative.", incidentService.createIncident(incident));
    }

    // ---- reservations
    @Test
    void overlappingReservationIsRejected() {
        reservations.insert(FakeDaos.reservation(PLATE, today.plusDays(1), today.plusDays(5), "Pending"));
        Reservation overlapping = FakeDaos.reservation(PLATE, today.plusDays(5), today.plusDays(7), "Pending");
        assertEquals("That vehicle has already been booked for those dates.",
                reservationService.createReservation(overlapping));
    }

    @Test
    void cancelledReservationsDoNotBlockTheVehicle() {
        reservations.insert(FakeDaos.reservation(PLATE, today.plusDays(1), today.plusDays(5), "Cancelled"));
        assertNull(reservationService.createReservation(
                FakeDaos.reservation(PLATE, today.plusDays(2), today.plusDays(3), "Pending")));
    }

    @Test
    void outOfServiceVehicleCannotBeBooked() {
        vehicles.data.get(0).setAvailability("Out of Service");
        assertEquals("That vehicle is out of service.", reservationService.createReservation(
                FakeDaos.reservation(PLATE, today.plusDays(2), today.plusDays(3), "Pending")));
    }

    @Test
    void reservationDatesAreValidated() {
        assertEquals("The start date cannot be earlier than today.",
                reservationService.validateRangeDates(today.minusDays(1), today));
        assertEquals("The end date cannot be earlier than the start date.",
                reservationService.validateRangeDates(today.plusDays(3), today.plusDays(1)));
        assertNull(reservationService.validateRangeDates(today, today));
    }

    @Test
    void reservationWithNullStatusIsRejectedInsteadOfCrashing() {
        Reservation r = FakeDaos.reservation(PLATE, today.plusDays(1), today.plusDays(2), null);
        assertEquals("The status is invalid.", reservationService.createReservation(r));
    }

    // ---- vehicles
    @Test
    void licensePlateRules() {
        assertTrue(vehicleService.isLicensePlateValid("1234BCD"));
        assertFalse(vehicleService.isLicensePlateValid("1111AAA"), "vowels are not used in Spanish plates");
        assertFalse(vehicleService.isLicensePlateValid("123BCD"));
        assertFalse(vehicleService.isLicensePlateValid(null));
    }

    @Test
    void lowercasePlateIsNormalisedOnCreate() {
        Vehicle v = FakeDaos.vehicle("5678fgh", "Available");
        assertNull(vehicleService.createVehicle(v));
        assertEquals("5678FGH", v.getLicensePlate());
    }
}
