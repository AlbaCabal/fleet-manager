package com.company.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {
    private final String LICENSE_PLATE = "1234ABC";
    private final String MODEL = "Toyota Corolla";
    private final int KILOMETERS = 50000;
    private final int PLAZAS = 5;
    private final String FUEL_TYPE = "Gasoline";
    private final String AVAILABLE = "Available";
    private final String TRANSMISSION_TYPE = "Automatic";
    private final long OFFICE_ID = 1L;

    private Vehicle createVehicle() {
        return new Vehicle(
                LICENSE_PLATE,
                MODEL,
                KILOMETERS,
                PLAZAS,
                FUEL_TYPE,
                AVAILABLE,
                TRANSMISSION_TYPE,
                OFFICE_ID
        );
    }

    @Test
    void testConstructorAsignaValueesCorrectamente() {
        Vehicle v = createVehicle();

        assertEquals(LICENSE_PLATE, v.getLicensePlate());
        assertEquals(MODEL, v.getModel());
        assertEquals(KILOMETERS, v.getKilometers());
        assertEquals(PLAZAS, v.getSeats());
        assertEquals(FUEL_TYPE, v.getFuelType());
        assertEquals(AVAILABLE, v.getAvailability());
        assertEquals(TRANSMISSION_TYPE, v.getTransmissionType());
        assertEquals(OFFICE_ID, v.getOfficeId());
    }

    @Test
    void testGetKilometers() {
        assertEquals(KILOMETERS, createVehicle().getKilometers());
    }

    @Test
    void testSetKilometers() {
        Vehicle v = createVehicle().setKilometers(75000);
        assertEquals(75000, v.getKilometers());
    }

    @Test
    void testEqualsConMismaLicensePlate() {
        Vehicle v1 = createVehicle();

        Vehicle v2 = new Vehicle(
                LICENSE_PLATE,
                "Opel",
                100000,
                3,
                "Electric",
                "Reserved",
                "Manual",
                3L
        );

        assertEquals(v1, v2);
    }

    @Test
    void testEqualsConDistintaLicensePlate() {
        Vehicle v1 = createVehicle();

        Vehicle v2 = createVehicle()
                .setLicensePlate("2222CCC");

        assertNotEquals(v1, v2);
    }

    @Test
    void testHashCodeIgualParaMismaLicensePlate() {

        Vehicle v1 = createVehicle();

        Vehicle v2 = new Vehicle(
                LICENSE_PLATE,
                "Opel",
                100000,
                3,
                "Electric",
                "Reserved",
                "Manual",
                3L
        );

        assertEquals(v1.hashCode(), v2.hashCode());
    }

    @Test
    void testHashCodeDistintoParaDistintaLicensePlate() {

        Vehicle v1 = createVehicle();

        Vehicle v2 = createVehicle()
                .setLicensePlate("9999ZZZ");

        assertNotEquals(v1.hashCode(), v2.hashCode());
    }
}