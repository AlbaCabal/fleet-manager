package com.company.service;

import com.company.database.*;
import com.company.model.*;

import java.time.LocalDate;
import java.util.ArrayList;

/** In-memory DAOs so the business logic can be unit-tested without a database. */
final class FakeDaos {
    private FakeDaos() { }

    static class Vehicles extends VehicleDAO {
        final ArrayList<Vehicle> data = new ArrayList<>();
        @Override public ArrayList<Vehicle> getAll() { return new ArrayList<>(data); }
        @Override public Vehicle searchById(String plate) {
            return data.stream().filter(v -> v.getLicensePlate().equalsIgnoreCase(plate)).findFirst().orElse(null);
        }
        @Override public boolean insert(Vehicle v) { return data.add(v); }
        @Override public boolean update(Vehicle v) { return true; } // objects are shared, already updated
        @Override public boolean delete(String plate) { return data.removeIf(v -> v.getLicensePlate().equals(plate)); }
    }

    static class Reservations extends ReservationDAO {
        final ArrayList<Reservation> data = new ArrayList<>();
        private long nextId = 1;
        @Override public ArrayList<Reservation> getAll() { return new ArrayList<>(data); }
        @Override public Reservation searchById(Long id) {
            return data.stream().filter(r -> r.getId() == id).findFirst().orElse(null);
        }
        @Override public boolean insert(Reservation r) { r.setId(nextId++); return data.add(r); }
        @Override public boolean update(Reservation r) { return true; }
    }

    static class Incidents extends IncidentDAO {
        final ArrayList<Incident> data = new ArrayList<>();
        private int nextId = 1;
        @Override public ArrayList<Incident> getAll() { return new ArrayList<>(data); }
        @Override public Incident searchById(Integer id) {
            return data.stream().filter(i -> i.getId() == id).findFirst().orElse(null);
        }
        @Override public boolean insert(Incident i) { i.setId(nextId++); return data.add(i); }
        @Override public boolean update(Incident i) { return true; }
    }

    static class Notifications extends NotificationDAO {
        final ArrayList<Notification> data = new ArrayList<>();
        @Override public boolean insert(Notification n) { return data.add(n); }
    }

    static class Employees extends EmployeeDAO {
        @Override public Employee searchById(Long id) { return new Employee(); } // every id exists
    }

    static Vehicle vehicle(String plate, String availability) {
        return new Vehicle(plate, "Test car", 1000, 5, "Gasoline", availability, "Manual", 1L);
    }

    static Reservation reservation(String plate, LocalDate start, LocalDate end, String status) {
        return new Reservation(0, plate, 1L, start, end, 0, "test", status);
    }
}
