package com.company.database;

import com.company.model.Incident;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/** Needs a MySQL database with schema.sql + seed.sql loaded (run with -Pintegration). */
@Tag("integration")
class IncidentDAOTest {
    private static final int ID_INCIDENT = 0;
    private static final Incident INCIDENT_TEST = new Incident(
            ID_INCIDENT,
            "1111AAA",
            "Maintenance",
            BigDecimal.valueOf(50.00),
            "Wheel changes",
            Date.valueOf("2026-06-01").toLocalDate(),
            null,
            Date.valueOf("2026-06-05").toLocalDate()
    );

    @Test
    void getAll() {
        IncidentDAO dao = new IncidentDAO();
        ArrayList<Incident> list = dao.getAll();

        assertFalse(list == null);
        assertNotNull(list);
    }

    @Test
    void insert() {
        IncidentDAO dao = new IncidentDAO();

        boolean result = dao.insert(INCIDENT_TEST);
        assertTrue(result);

        assertTrue(INCIDENT_TEST.getId() > 0);
        dao.delete(INCIDENT_TEST.getId());
    }

    @Test
    void delete() {
        IncidentDAO dao = new IncidentDAO();

        dao.insert(INCIDENT_TEST);
        int generatedId = INCIDENT_TEST.getId();
        boolean result = dao.delete(generatedId);
        assertTrue(result);
        boolean resultDoesNotExist = dao.delete(999999);
        assertFalse(resultDoesNotExist);
    }

    @Test
    void searchById() {
        IncidentDAO dao = new IncidentDAO();

        dao.insert(INCIDENT_TEST);
        int generatedId = INCIDENT_TEST.getId();
        Incident found = dao.searchById(generatedId);
        assertNotNull(found);

        assertEquals(generatedId, found.getId());
        assertEquals("1111AAA", found.getVehicleLicensePlate());
        assertEquals("Maintenance", found.getType());

        assertEquals(0, BigDecimal.valueOf(50.00).compareTo(found.getCost()));
        assertEquals("Wheel changes", found.getDescription());
        assertEquals(LocalDate.of(2026, 6, 1), found.getStartDate());
        assertNull(found.getEndDate());
        assertEquals(LocalDate.of(2026, 6, 5), found.getExpectedEndDate());
        assertNull(dao.searchById(999999));

        dao.delete(generatedId);
    }

    @Test
    void searchByName() {
        IncidentDAO dao = new IncidentDAO();
        dao.insert(INCIDENT_TEST);

        Incident foundLowercase = dao.searchByName("1111aaa");
        assertNotNull(foundLowercase);

        Incident foundUppercase = dao.searchByName("1111AAA");
        assertNotNull(foundUppercase);
        assertEquals(foundLowercase.getId(), foundUppercase.getId());
        assertNull(dao.searchByName("XXXXXXX"));

        dao.delete(INCIDENT_TEST.getId());
    }

    @Test
    void update() {
        IncidentDAO dao = new IncidentDAO();
        dao.insert(INCIDENT_TEST);
        int generatedId = INCIDENT_TEST.getId();

        Incident incidentUpdated = new Incident(
                generatedId,
                "1111AAA",
                "Maintenance",
                BigDecimal.valueOf(100),
                "It’s leaking oil",
                LocalDate.of(2028, 5, 20),
                null,
                LocalDate.of(2028, 5, 28)
        );

        boolean result = dao.update(incidentUpdated);
        assertTrue(result);

        Incident verification = dao.searchById(generatedId);
        System.out.println(verification);
        assertNotNull(verification);

        assertEquals("1111AAA", verification.getVehicleLicensePlate());
        assertEquals("Maintenance", verification.getType());

        assertEquals(0, BigDecimal.valueOf(100).compareTo(verification.getCost()));

        assertEquals("It’s leaking oil", verification.getDescription());
        assertEquals(LocalDate.of(2028, 5, 20), verification.getStartDate());
        assertNull(verification.getEndDate());
        assertEquals(LocalDate.of(2028, 5, 28), verification.getExpectedEndDate());

        Incident noExists = new Incident(
                999999,
                "XXXXXXX",
                "Breakdown",
                BigDecimal.ZERO,
                "X",
                LocalDate.of(2000, 1, 1),
                null,
                LocalDate.of(2000, 1, 1)
        );

        assertFalse(dao.update(noExists));
        dao.delete(generatedId);
    }
}