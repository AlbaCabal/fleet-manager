package com.company.database;

import com.company.model.Vehicle;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Needs a MySQL database with schema.sql + seed.sql loaded (run with -Pintegration). */
@Tag("integration")
class VehicleDAOTest {
    private static final String LICENSE_PLATE_TEST = "TEST001";
    private static final Vehicle VEHICLE_TEST = new Vehicle(
            LICENSE_PLATE_TEST,
            "Toyota Corolla",
            50000,
            5,
            "Gasoline",
            "Available",
            "Manual",
            1L
    );


    @Test
    void getAll() {
        VehicleDAO dao = new VehicleDAO();
        ArrayList<Vehicle> list = dao.getAll();

        assertEquals(false, list == null);
        assertNotNull(list);
    }


    @Test
    void insert() {
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE_TEST);

        boolean result = dao.insert(VEHICLE_TEST);
        assertEquals(true, result);

        boolean duplicateResult = dao.insert(VEHICLE_TEST);
        assertEquals(false, duplicateResult);

        dao.delete(LICENSE_PLATE_TEST);
    }

    @Test
    void delete() {
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE_TEST);
        dao.insert(VEHICLE_TEST);

        boolean result = dao.delete(LICENSE_PLATE_TEST);
        assertEquals(true, result);

        boolean resultDoesNotExist = dao.delete("XXXXXXX");
        assertEquals(false, resultDoesNotExist);
    }


    @Test
    void searchById() {
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE_TEST);
        dao.insert(VEHICLE_TEST);

        Vehicle found = dao.searchById(LICENSE_PLATE_TEST);

        assertEquals(LICENSE_PLATE_TEST, found.getLicensePlate());
        assertEquals("Toyota Corolla", found.getModel());
        assertEquals(50000, found.getKilometers());
        assertEquals(5, found.getSeats());
        assertEquals("Gasoline", found.getFuelType());
        assertEquals("Available", found.getAvailability());
        assertEquals("Manual", found.getTransmissionType());
        assertEquals(1L, found.getOfficeId());

        Vehicle noExists = dao.searchById("XXXXXXX");
        assertEquals(null, noExists);

        dao.delete(LICENSE_PLATE_TEST);
    }


    @Test
    void searchByName() {
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE_TEST);
        dao.insert(VEHICLE_TEST);

        Vehicle foundLowercase = dao.searchByName("test001");
        assertEquals(LICENSE_PLATE_TEST, foundLowercase.getLicensePlate());

        Vehicle foundUppercase = dao.searchByName("TEST001");
        assertEquals(LICENSE_PLATE_TEST, foundUppercase.getLicensePlate());

        Vehicle noExists = dao.searchByName("XXXXXXX");
        assertEquals(null, noExists);

        dao.delete(LICENSE_PLATE_TEST);
    }


    @Test
    void update() {
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE_TEST);
        dao.insert(VEHICLE_TEST);

        Vehicle updatedVehicle = new Vehicle(
                LICENSE_PLATE_TEST,
                "Toyota Corolla",
                75000,
                5,
                "Gasoline",
                "Out of Service",
                "Manual",
                2L
        );

        boolean result = dao.update(updatedVehicle);
        assertEquals(true, result);

        Vehicle verification = dao.searchById(LICENSE_PLATE_TEST);

        assertEquals(75000, verification.getKilometers());
        assertEquals("Out of Service", verification.getAvailability());
        assertEquals(2L, verification.getOfficeId());

        Vehicle noExists = new Vehicle(
                "XXXXXXX",
                "X",
                0,
                0,
                "Gasoline",
                "Available",
                "Manual",
                0L
        );

        boolean resultNotFound = dao.update(noExists);
        assertEquals(false, resultNotFound);

        dao.delete(LICENSE_PLATE_TEST);
    }


    @Test
    void searchByOffice() {
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE_TEST);
        dao.insert(VEHICLE_TEST);

        ArrayList<Vehicle> list = dao.searchByOffice(1L);

        assertEquals(false, list == null);
        assertEquals(true, list.size() >= 1);

        long[] officesFound = new long[list.size()];
        long[] officesExpected = new long[list.size()];
        for (int i = 0; i < list.size(); i++) {
            officesFound[i] = list.get(i).getOfficeId();
            officesExpected[i] = 1L;
        }
        assertArrayEquals(officesExpected, officesFound);

        ArrayList<Vehicle> emptyList = dao.searchByOffice(9999L);
        assertEquals(0, emptyList.size());

        dao.delete(LICENSE_PLATE_TEST);
    }
}