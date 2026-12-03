package com.company.database;

import com.company.model.Reservation;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/** Needs a MySQL database with schema.sql + seed.sql loaded (run with -Pintegration). */
@Tag("integration")
class ReservationDAOTest {

    private static final Reservation RESERVATIONTION_TEST = new Reservation(
            0,
            "2222BBB",
            1,
            LocalDate.of(2026, 6, 1),
            LocalDate.of(2026, 6, 5),
            350,
            "Transfer to another office",
            "Active"
    );

    @Test
    void getAll() {
        ReservationDAO dao = new ReservationDAO();
        ArrayList<Reservation> list = dao.getAll();

        assertFalse(list == null);
        assertNotNull(list);
    }

    @Test
    void insert() {
        ReservationDAO dao = new ReservationDAO();

        boolean result = dao.insert(RESERVATIONTION_TEST);
        assertTrue(result);

        assertTrue(RESERVATIONTION_TEST.getId() > 0);

        dao.delete(RESERVATIONTION_TEST.getId());
    }

    @Test
    void delete() {
        ReservationDAO dao = new ReservationDAO();

        dao.insert(RESERVATIONTION_TEST);

        long generatedID = RESERVATIONTION_TEST.getId();

        assertTrue(dao.delete(generatedID));
        assertFalse(dao.delete(9999L));
    }

    @Test
    void searchById() {
        ReservationDAO dao = new ReservationDAO();

        dao.insert(RESERVATIONTION_TEST);

        long generatedID = RESERVATIONTION_TEST.getId();

        Reservation found = dao.searchById(generatedID);

        assertNotNull(found);

        assertEquals(generatedID, found.getId());
        assertEquals("2222BBB", found.getLicensePlate());
        assertEquals(1, found.getEmployeeId());

        assertEquals(LocalDate.of(2026, 6, 1), found.getStartDate());
        assertEquals(LocalDate.of(2026, 6, 5), found.getEndDate());

        assertEquals(350, found.getKilometersTraveled());
        assertEquals("Transfer to another office", found.getPurpose());

        assertEquals("Active", found.getStatus());

        assertNull(dao.searchById(9999L));

        dao.delete(generatedID);
    }

    @Test
    void searchByName() {
        ReservationDAO dao = new ReservationDAO();

        dao.insert(RESERVATIONTION_TEST);

        Reservation foundLowercase = dao.searchByName("2222bbb");
        assertNotNull(foundLowercase);

        Reservation foundUppercase = dao.searchByName("2222BBB");
        assertNotNull(foundUppercase);

        assertEquals(foundLowercase.getId(), foundUppercase.getId());

        assertNull(dao.searchByName("XXXXXXX"));

        dao.delete(RESERVATIONTION_TEST.getId());
    }

    @Test
    void update() {
        ReservationDAO dao = new ReservationDAO();
        dao.insert(RESERVATIONTION_TEST);
        long generatedID = RESERVATIONTION_TEST.getId();

        Reservation reservationUpdated = new Reservation(
                generatedID,
                "2222BBB",
                1,
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2027, 7, 5),
                520,
                "Client visits",
                "Cancelled"
        );

        assertTrue(dao.update(reservationUpdated));

        Reservation verification = dao.searchById(generatedID);

        assertNotNull(verification);

        assertEquals("2222BBB", verification.getLicensePlate());
        assertEquals(1, verification.getEmployeeId());

        assertEquals(LocalDate.of(2026, 6, 1), verification.getStartDate());
        assertEquals(LocalDate.of(2027, 7, 5), verification.getEndDate());

        assertEquals(520, verification.getKilometersTraveled());
        assertEquals("Client visits", verification.getPurpose());
        assertEquals("Cancelled", verification.getStatus());

        Reservation noExists = new Reservation(
                7777,
                "0000000C",
                40,
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2027, 7, 5),
                100,
                "Test",
                "Cancelled"
        );
        assertFalse(dao.update(noExists));

        dao.delete(generatedID);
    }
}