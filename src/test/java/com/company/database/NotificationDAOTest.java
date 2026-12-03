package com.company.database;

import com.company.model.Notification;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/** Needs a MySQL database with schema.sql + seed.sql loaded (run with -Pintegration). */
@Tag("integration")
class NotificationDAOTest {

    private static final int ID_NOTIFICATION = 0;
    private static final Notification NOTIFICATION_TEST = new Notification(
            ID_NOTIFICATION,
            2,
            1,
            4,
            Date.valueOf("2025-06-05").toLocalDate(),
            true,
            "Reservation X has been cancelled"
    );

    @Test
    void getAll() {
        NotificationDAO dao = new NotificationDAO();
        ArrayList<Notification> list = dao.getAll();

        assertFalse(list == null);
        assertNotNull(list);
    }

    @Test
    void insert() {
        NotificationDAO dao = new NotificationDAO();

        boolean result = dao.insert(NOTIFICATION_TEST);
        assertTrue(result);

        assertTrue(NOTIFICATION_TEST.getId() > 0);
        dao.delete(NOTIFICATION_TEST.getId());
    }

    @Test
    void delete() {
        NotificationDAO dao = new NotificationDAO();

        dao.insert(NOTIFICATION_TEST);
        int generatedID = NOTIFICATION_TEST.getId();
        boolean result = dao.delete(generatedID);
        assertTrue(result);
        boolean resultDoesNotExist = dao.delete(9999);
        assertFalse(resultDoesNotExist);
    }

    @Test
    void searchById() {
        NotificationDAO dao = new NotificationDAO();

        dao.insert(NOTIFICATION_TEST);
        int generatedID = NOTIFICATION_TEST.getId();
        Notification found = dao.searchById(generatedID);
        assertNotNull(found);

        assertEquals(generatedID, found.getId());
        assertEquals(2, found.getIdIncident());
        assertEquals(1, found.getEmployeeId());
        assertEquals(4, found.getReservationId());

        assertEquals(LocalDate.of(2025, 6, 5), found.getDate());
        assertEquals("Reservation X has been cancelled", found.getComment());

        dao.delete(generatedID);
    }

    @Test
    void searchByName() {
        NotificationDAO dao = new NotificationDAO();
        dao.insert(NOTIFICATION_TEST);

        Notification foundLowercase = dao.searchByName("Reservation X has been cancelled");
        assertNotNull(foundLowercase);

        Notification foundUppercase = dao.searchByName("Reservation X has been cancelled");
        assertNotNull(foundUppercase);
        assertEquals(foundLowercase.getId(), foundUppercase.getId());
        assertNull(dao.searchByName("XXXXXXX"));

        dao.delete(NOTIFICATION_TEST.getId());
    }

    @Test
    void update() {
        NotificationDAO dao = new NotificationDAO();
        dao.insert(NOTIFICATION_TEST);
        int generatedID = NOTIFICATION_TEST.getId();

        Notification updatedReservation = new Notification(
                generatedID,
                2,
                1,
                4,
                Date.valueOf("2025-06-05").toLocalDate(),
                false,
                "CHANGE: Reservation X has been cancelled"
        );

        boolean result = dao.update(updatedReservation);
        assertTrue(result);

        Notification verification = dao.searchById(generatedID);
        assertNotNull(verification);

        assertEquals(4, verification.getReservationId());
        assertEquals(1, verification.getEmployeeId());
        assertEquals(2, verification.getIdIncident());

        assertEquals("CHANGE: Reservation X has been cancelled", verification.getComment());


        Notification noExists = new Notification(
                7777,
                3,
                2,
                1,
                Date.valueOf("2026-06-01").toLocalDate(),
                true,
                "Reservation cancelled"
        );
        assertFalse(dao.update(noExists));

        dao.delete(generatedID);
    }
}