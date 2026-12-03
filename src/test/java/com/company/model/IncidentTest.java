package com.company.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class IncidentTest {
    private final int ID = 1;
    private final String LICENSE_PLATE = "1234ABC";
    private final String TYPE = "Breakdown";
    private final BigDecimal PRICE = new BigDecimal("250.00");
    private final String DESCRIPTION = "Description";
    private final LocalDate START_DATE = LocalDate.of(2025, 6, 1);
    private final LocalDate END_DATE = LocalDate.of(2025, 6, 10);
    private final LocalDate EXPECTED_END_DATE = LocalDate.of(2025, 6, 8);

    private Incident createIncident() {
        return new Incident(ID, LICENSE_PLATE, TYPE, PRICE, DESCRIPTION, START_DATE, END_DATE, EXPECTED_END_DATE);
    }

    @Test
    void testCreationInstance() {
        assertNotNull(createIncident());
    }

    @Test
    void testConstructorAsignaValueesCorrectamente() {
        Incident i = createIncident();
        assertEquals(ID, i.getId());
        assertEquals(LICENSE_PLATE, i.getVehicleLicensePlate());
        assertEquals(TYPE, i.getType());
        assertEquals(DESCRIPTION, i.getDescription());
        assertEquals(PRICE, i.getCost());
        assertEquals(START_DATE, i.getStartDate());
        assertEquals(END_DATE, i.getEndDate());
        assertEquals(EXPECTED_END_DATE, i.getExpectedEndDate());
    }

    @Test
    void testGetId() {
        assertEquals(ID, createIncident().getId());
    }

    @Test
    void testGetVehicleLicensePlate() {
        assertEquals(LICENSE_PLATE, createIncident().getVehicleLicensePlate());
    }

    @Test
    void testGetType() {
        assertEquals(TYPE, createIncident().getType());
    }

    @Test
    void testGetPrice() {
        assertEquals(PRICE, createIncident().getCost());
    }

    @Test
    void testGetDescription() {
        assertEquals(DESCRIPTION, createIncident().getDescription());
    }

    @Test
    void testGetStartDate() {
        assertEquals(START_DATE, createIncident().getStartDate());
    }

    @Test
    void testGetEndDate() {
        assertEquals(END_DATE, createIncident().getEndDate());
    }

    @Test
    void testGetExpectedEndDate() {
        assertEquals(EXPECTED_END_DATE, createIncident().getExpectedEndDate());
    }

    @Test
    void testSetId() {
        Incident i = createIncident().setId(99);
        assertEquals(99, i.getId());
    }

    @Test
    void testSetVehicleLicensePlate() {
        Incident i = createIncident().setVehicleLicensePlate("9999ZZZ");
        assertEquals("9999ZZZ", i.getVehicleLicensePlate());
    }

    @Test
    void testSetType() {
        Incident i = createIncident().setType("Maintenance");
        assertEquals("Maintenance", i.getType());
    }

    @Test
    void testSetPrice() {
        BigDecimal newValue = new BigDecimal("400.00");
        Incident i = createIncident().setCost(newValue);
        assertEquals(newValue, i.getCost());
    }

    @Test
    void testSetDescription() {
        String newValue = "Incident - mantenimeinto, cambiar ruedas";
        Incident i = createIncident().setDescription(newValue);
        assertEquals(newValue, i.getDescription());
    }

    @Test
    void testSetStartDate() {
        LocalDate newValue = LocalDate.of(2025, 7, 1);
        Incident i = createIncident().setStartDate(newValue);
        assertEquals(newValue, i.getStartDate());
    }

    @Test
    void testSetEndDate() {
        LocalDate newValue = LocalDate.of(2025, 7, 15);
        Incident i = createIncident().setEndDate(newValue);
        assertEquals(newValue, i.getEndDate());
    }

    @Test
    void testSetExpectedEndDate() {
        LocalDate newValue = LocalDate.of(2025, 7, 10);
        Incident i = createIncident().setExpectedEndDate(newValue);
        assertEquals(newValue, i.getExpectedEndDate());
    }

    // Setters devuelven this
    @Test
    void testSetterDevuelveThis() {
        Incident i = createIncident();
        assertSame(i, i.setType("Maintenance"));
    }

    // toString
    @Test
    void testToStringConhasId() {
        assertTrue(createIncident().toString().contains("id=1"));
    }

    @Test
    void testToStringConhasLicensePlate() {
        assertTrue(createIncident().toString().contains("1234ABC"));
    }

    @Test
    void testToStringConhasType() {
        assertTrue(createIncident().toString().contains("Breakdown"));
    }

    // equals y hashCode
    @Test
    void testEqualsConMismoId() {
        Incident i1 = createIncident();
        Incident i2 = new Incident(ID, "9999ZZZ", "Maintenance", BigDecimal.valueOf(100), "Cambiar aceite",
                LocalDate.now(), null, null);
        assertEquals(i1, i2);
    }

    @Test
    void testEqualsConDistintoId() {
        Incident i1 = createIncident();
        Incident i2 = createIncident().setId(2);
        assertNotEquals(i1, i2);
    }

    @Test
    void testEqualsConNull() {
        assertNotEquals(null, createIncident());
    }

    @Test
    void testEqualsConOtraClase() {
        assertNotEquals("text", createIncident());
    }

    @Test
    void testHashCodeIgualParaMismoId() {
        Incident i1 = createIncident();
        Incident i2 = new Incident(ID, "9999ZZZ", "Maintenance", BigDecimal.valueOf(100), "Cambiar aceite",
                LocalDate.now(), null, null);
        assertEquals(i1.hashCode(), i2.hashCode());
    }

    @Test
    void testHashCodeDistintoParaDistintoId() {
        Incident i1 = createIncident();
        Incident i2 = createIncident().setId(2);
        assertNotEquals(i1.hashCode(), i2.hashCode());
    }
}