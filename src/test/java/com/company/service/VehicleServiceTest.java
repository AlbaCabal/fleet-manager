package com.company.service;

import com.company.database.VehicleDAO;
import com.company.model.Vehicle;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Needs a MySQL database with schema.sql + seed.sql loaded (run with -Pintegration). */
@Tag("integration")
class VehicleServiceTest {

    private static final String LICENSE_PLATE = "1234BCD";

    private Vehicle createVehicle() {
        return new Vehicle(
                LICENSE_PLATE,
                "Toyota Corolla",
                10000,
                5,
                "Gasoline",
                "Available",
                "Manual",
                1L
        );
    }

    @Test
    void createVehicleCorrectly() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        String result = service.createVehicle(createVehicle());
        assertNull(result);
        dao.delete(LICENSE_PLATE);
    }

    @Test
    void createDuplicateVehicle() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        dao.insert(createVehicle());
        String result = service.createVehicle(createVehicle());
        assertTrue(result.contains("already exists"));
        dao.delete(LICENSE_PLATE);
    }

    @Test
    void createVehicleNullLicensePlate() {
        VehicleService service = new VehicleService();
        Vehicle v = createVehicle();

        v.setLicensePlate("");
        String result = service.createVehicle(v);
        assertTrue(result.startsWith("The number plate must be valid"));
    }

    @Test
    void updateVehicleCorrectly() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        dao.insert(createVehicle());

        Vehicle updated = createVehicle();
        updated.setKilometers(50000);
        updated.setAvailability("Out of Service");
        updated.setOfficeId(2L);

        String result = service.updateVehicle(updated);
        assertNull(result);
        dao.delete(LICENSE_PLATE);
    }

    @Test
    void updateVehicleDoesNotExist() {
        VehicleService service = new VehicleService();

        Vehicle v = createVehicle();
        String result = service.updateVehicle(v);
        assertTrue(result.contains("no vehicle"));
    }

    @Test
    void deleteVehicleCorrectly() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        dao.insert(createVehicle());
        String result = service.deleteVehicle(LICENSE_PLATE);
        assertNull(result);
    }

    @Test
    void deleteNonExistentVehicle() {
        VehicleService service = new VehicleService();

        String result = service.deleteVehicle("XXXXXXX");
        assertTrue(result.contains("There is no vehicle with the number plate XXXXXXX"));
    }

    @Test
    void getByExistingLicensePlate() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        dao.insert(createVehicle());
        Vehicle found = service.getByLicensePlate(LICENSE_PLATE);
        assertEquals(LICENSE_PLATE, found.getLicensePlate());
        dao.delete(LICENSE_PLATE);
    }

    @Test
    void getByLicencePlateDoesNotExist() {
        VehicleService service = new VehicleService();

        Vehicle found = service.getByLicensePlate("XXXXXXX");
        assertNull(found);
    }

    @Test
    void existsLicensePlate() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        dao.insert(createVehicle());
        assertTrue(service.existsLicensePlate(LICENSE_PLATE));
        dao.delete(LICENSE_PLATE);
    }

    @Test
    void noExistsLicensePlate() {
        VehicleService service = new VehicleService();
        assertFalse(service.existsLicensePlate("XXXXXXX"));
    }

    @Test
    void markOutOfService() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        dao.insert(createVehicle());

        String result = service.markOutOfService(LICENSE_PLATE);
        assertEquals("Vehicle marked as out of service.", result);
        dao.delete(LICENSE_PLATE);
    }

    @Test
    void markAvailable() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        Vehicle v = createVehicle();
        v.setAvailability("Out of Service");
        dao.insert(v);

        String result = service.markAvailable(LICENSE_PLATE);
        assertEquals("Vehicle marked as available.", result);
        dao.delete(LICENSE_PLATE);
    }

    @Test
    void getByOffice() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        dao.insert(createVehicle());

        ArrayList<Vehicle> list = service.getByOffice(1L);
        assertTrue(!list.isEmpty());

        long[] obtained = new long[list.size()];
        long[] expected = new long[list.size()];

        for (int i = 0; i < list.size(); i++) {
            obtained[i] = list.get(i).getOfficeId();
            expected[i] = 1L;
        }
        assertArrayEquals(expected, obtained);
        dao.delete(LICENSE_PLATE);
    }

    @Test
    void getAvailable() {
        VehicleService service = new VehicleService();
        VehicleDAO dao = new VehicleDAO();

        dao.delete(LICENSE_PLATE);
        dao.insert(createVehicle());

        List<Vehicle> available = service.getAvailable();
        assertTrue(!available.isEmpty());
        dao.delete(LICENSE_PLATE);
    }
}