package com.company.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    private final long ID = 1L;
    private final String LICENSE_PLATE = "1234ABC";
    private final long ID_EMPLOYEE = 5L;
    private final LocalDate START_DATE = LocalDate.of(2025, 6, 1);
    private final LocalDate END_DATE = LocalDate.of(2025, 6, 7);
    private final int KILOMETERS_TRAVELED = 250;
    private final String MOTIVO = "Visita a cliente";
    private final String ESTADO = "Pending";

    private Reservation createReservation() {
        return new Reservation(
                ID,
                LICENSE_PLATE,
                ID_EMPLOYEE,
                START_DATE,
                END_DATE,
                KILOMETERS_TRAVELED,
                MOTIVO,
                ESTADO
        );
    }

    // CREACIÓN

    @Test
    void testCreacionInstance() {
        assertNotNull(createReservation());
    }

    @Test
    void testConstructorAsignaValueesCorrectamente() {

        Reservation r = createReservation();

        assertEquals(ID, r.getId());
        assertEquals(LICENSE_PLATE, r.getLicensePlate());
        assertEquals(ID_EMPLOYEE, r.getEmployeeId());
        assertEquals(START_DATE, r.getStartDate());
        assertEquals(END_DATE, r.getEndDate());
        assertEquals(KILOMETERS_TRAVELED, r.getKilometersTraveled());
        assertEquals(MOTIVO, r.getPurpose());
        assertEquals(ESTADO, r.getStatus());
    }

    // GETTERS

    @Test
    void testGetId() {
        assertEquals(ID, createReservation().getId());
    }

    @Test
    void testGetLicensePlate() {
        assertEquals(LICENSE_PLATE, createReservation().getLicensePlate());
    }

    @Test
    void testGetEmployeeId() {
        assertEquals(ID_EMPLOYEE, createReservation().getEmployeeId());
    }

    @Test
    void testGetStartDate() {
        assertEquals(START_DATE, createReservation().getStartDate());
    }

    @Test
    void testGetEndDate() {
        assertEquals(END_DATE, createReservation().getEndDate());
    }

    @Test
    void testGetKilometersTraveled() {
        assertEquals(KILOMETERS_TRAVELED, createReservation().getKilometersTraveled());
    }

    @Test
    void testGetPurpose() {
        assertEquals(MOTIVO, createReservation().getPurpose());
    }

    @Test
    void testGetStatus() {
        assertEquals(ESTADO, createReservation().getStatus());
    }

    // SETTERS

    @Test
    void testSetId() {
        Reservation r = createReservation().setId(99L);
        assertEquals(99L, r.getId());
    }

    @Test
    void testSetLicensePlate() {
        Reservation r = createReservation().setLicensePlate("9999ZZZ");
        assertEquals("9999ZZZ", r.getLicensePlate());
    }

    @Test
    void testSetEmployeeId() {
        Reservation r = createReservation().setEmployeeId(10L);
        assertEquals(10L, r.getEmployeeId());
    }

    @Test
    void testSetStartDate() {

        LocalDate newValue = LocalDate.of(2025, 7, 1);

        Reservation r = createReservation()
                .setStartDate(newValue);

        assertEquals(newValue, r.getStartDate());
    }

    @Test
    void testSetEndDate() {

        LocalDate newValue = LocalDate.of(2025, 7, 15);

        Reservation r = createReservation()
                .setEndDate(newValue);

        assertEquals(newValue, r.getEndDate());
    }

    @Test
    void testSetKilometersTraveled() {

        Reservation r = createReservation()
                .setKilometersTraveled(500);

        assertEquals(500, r.getKilometersTraveled());
    }

    @Test
    void testSetPurpose() {

        Reservation r = createReservation()
                .setPurpose("Traslado de material");

        assertEquals(
                "Traslado de material",
                r.getPurpose()
        );
    }

    @Test
    void testSetStatus() {

        Reservation r = createReservation()
                .setStatus("Active");

        assertEquals(
                "Active",
                r.getStatus()
        );
    }

    // DEVUELVE THIS

    @Test
    void testSetterDevuelveThisParaEncadenar() {

        Reservation r = createReservation();

        assertSame(
                r,
                r.setStatus("Completed")
        );
    }

    // TOSTRING

    @Test
    void testToStringConhasId() {
        assertTrue(
                createReservation()
                        .toString()
                        .contains("id=1")
        );
    }

    @Test
    void testToStringConhasLicensePlate() {
        assertTrue(
                createReservation()
                        .toString()
                        .contains("1234ABC")
        );
    }

    @Test
    void testToStringConhasStatus() {
        assertTrue(
                createReservation()
                        .toString()
                        .contains("Pending")
        );
    }

    @Test
    void testToStringConhasPurpose() {
        assertTrue(
                createReservation()
                        .toString()
                        .contains("Visita a cliente")
        );
    }

    // NULL

    @Test
    void testPurposeCanSerNull() {

        Reservation r = new Reservation(
                ID,
                LICENSE_PLATE,
                ID_EMPLOYEE,
                START_DATE,
                END_DATE,
                KILOMETERS_TRAVELED,
                null,
                ESTADO
        );

        assertNull(r.getPurpose());
    }

    // EQUALS

    @Test
    void testEqualsConMismoId() {

        Reservation r1 = createReservation();

        Reservation r2 = new Reservation(
                ID,
                "9999ZZZ",
                99L,
                LocalDate.now(),
                LocalDate.now(),
                0,
                "Other purpose",
                "Cancelled"
        );

        assertEquals(r1, r2);
    }

    @Test
    void testEqualsConDistintoId() {

        Reservation r1 = createReservation();

        Reservation r2 = createReservation()
                .setId(2L);

        assertNotEquals(r1, r2);
    }

    @Test
    void testEqualsConNull() {
        assertNotEquals(null, createReservation());
    }

    @Test
    void testEqualsConOtraClase() {
        assertNotEquals("text", createReservation());
    }

    // HASHCODE

    @Test
    void testHashCodeIgualParaMismoId() {

        Reservation r1 = createReservation();

        Reservation r2 = new Reservation(
                ID,
                "9999ZZZ",
                99L,
                LocalDate.now(),
                LocalDate.now(),
                0,
                "Other purpose",
                "Cancelled"
        );

        assertEquals(
                r1.hashCode(),
                r2.hashCode()
        );
    }

    @Test
    void testHashCodeDistintoParaDistintoId() {

        Reservation r1 = createReservation();

        Reservation r2 = createReservation()
                .setId(2L);

        assertNotEquals(
                r1.hashCode(),
                r2.hashCode()
        );
    }
}