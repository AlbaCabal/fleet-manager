package com.company.service;

import com.company.model.Incident;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Needs a MySQL database with schema.sql + seed.sql loaded (run with -Pintegration). */
@Tag("integration")
class IncidentServiceTest {

    private Incident createIncident() {
        return new Incident(
                0,
                "4444DDD",
                "Breakdown",
                BigDecimal.valueOf(500),
                "Broken engine",
                LocalDate.now(),
                null,
                LocalDate.now().plusDays(7)
        );
    }

    @Test
    void getAll() {
        IncidentService service = new IncidentService();
        assertNotNull(service.getAll());
    }

    @Test
    void searchByInvalidId() {
        IncidentService service = new IncidentService();
        assertNull(service.searchById(0));
    }

    @Test
    void createNullIncident() {
        IncidentService service = new IncidentService();
        assertEquals("The incident can't be null.", service.createIncident(null));
    }

    @Test
    void createIncidentWithoutLicensePlate() {
        IncidentService service = new IncidentService();

        Incident incident = createIncident();
        incident.setVehicleLicensePlate("");
        assertEquals("The license plate is required.", service.createIncident(incident));
    }

    @Test
    void createIncidentInvalidType() {
        IncidentService service = new IncidentService();

        Incident incident = createIncident();
        incident.setType("Invented");
        assertEquals("The incident type is invalid.", service.createIncident(incident));
    }

    @Test
    void createIncidentWithoutStartDate() {
        IncidentService service = new IncidentService();

        Incident incident = createIncident();
        incident.setStartDate(null);
        assertEquals("The start date is required.", service.createIncident(incident));
    }

    @Test
    void closeIncidentNoExists() {
        IncidentService service = new IncidentService();
        assertEquals("The incident does not exist.", service.closeIncident(999999, LocalDate.now()));
    }

    @Test
    void deleteIncidentNoExists() {
        IncidentService service = new IncidentService();
        assertEquals("The incident does not exist.", service.deleteIncident(999999));
    }
}