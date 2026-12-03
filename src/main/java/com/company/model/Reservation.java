package com.company.model;

import java.time.LocalDate;
import java.util.Objects;

public class Reservation {
    private long id;
    private String licensePlate;
    private long employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private int kilometersTraveled;
    private String purpose;
    private String status;

    public Reservation(long id, String licensePlate, long employeeId, LocalDate startDate, LocalDate endDate, int kilometersTraveled, String purpose, String status) {
        this.id = id;
        this.licensePlate = licensePlate;
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.kilometersTraveled = kilometersTraveled;
        this.purpose = purpose;
        this.status = status;
    }

    public Reservation() {
    }

    public long getId() {
        return id;
    }

    public Reservation setId(long id) {
        this.id = id;
        return this;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public Reservation setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
        return this;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public Reservation setStartDate(LocalDate startDate) {
        this.startDate = startDate;
        return this;
    }

    public long getEmployeeId() {
        return employeeId;
    }

    public Reservation setEmployeeId(long employeeId) {
        this.employeeId = employeeId;
        return this;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Reservation setEndDate(LocalDate endDate) {
        this.endDate = endDate;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public Reservation setStatus(String status) {
        this.status = status;
        return this;
    }

    public int getKilometersTraveled() {
        return kilometersTraveled;
    }

    public Reservation setKilometersTraveled(int kilometersTraveled) {
        this.kilometersTraveled = kilometersTraveled;
        return this;
    }

    public String getPurpose() {
        return purpose;
    }

    public Reservation setPurpose(String purpose) {
        this.purpose = purpose;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Reservation reservation = (Reservation) o;
        return id == reservation.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", licensePlate='" + licensePlate + '\'' +
                ", employeeId=" + employeeId +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", kilometersTraveled=" + kilometersTraveled +
                ", purpose='" + purpose + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
