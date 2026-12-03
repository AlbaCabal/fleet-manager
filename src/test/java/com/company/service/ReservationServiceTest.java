package com.company.service;

import com.company.model.Reservation;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Needs a MySQL database with schema.sql + seed.sql loaded (run with -Pintegration). */
@Tag("integration")
class ReservationServiceTest {

    private Reservation createReservation() {
        return new Reservation(
                0,
                "3333CCC",
                1L,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5),
                100,
                "Business trip",
                "Pending"
        );
    }

    @Test
    void getAll() {
        ReservationService service = new ReservationService();
        assertNotNull(service.getAll());
    }

    @Test
    void createReservationNull() {
        ReservationService service = new ReservationService();
        assertEquals("The reservation cannot be void.", service.createReservation(null));
    }

    @Test
    void deleteReservationNoExists() {
        ReservationService service = new ReservationService();
        assertEquals("The booking does not exist.", service.deleteReservation(999999));
    }

    @Test
    void updateReservationNoExists() {
        ReservationService service = new ReservationService();

        Reservation reservation = createReservation();
        reservation.setId(999999);
        assertEquals("The booking does not exist.", service.updateReservation(reservation));
    }

    @Test
    void createReservationStatusInvalid() {
        ReservationService service = new ReservationService();

        Reservation reservation = createReservation();

        reservation.setStatus("XXX");
        String result = service.createReservation(reservation);
        assertEquals("The status is invalid.", result);
    }

    @Test
    void createReservationInvalidKilometres() {
        ReservationService service = new ReservationService();

        Reservation reservation = createReservation();
        reservation.setKilometersTraveled(-1);
        assertEquals("The distance travelled must be greater than or equal to zero.", service.createReservation(reservation));
    }
}