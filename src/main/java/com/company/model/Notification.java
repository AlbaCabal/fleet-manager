package com.company.model;

import java.time.LocalDate;
import java.util.Objects;

public class Notification {
    private int id;
    private int idIncident;
    private long employeeId;
    private int reservationId;
    private LocalDate date;
    private boolean read;
    private String comment;

    public Notification(int id, int idIncident, long employeeId, int reservationId, LocalDate date, boolean read, String comment) {
        this.id = id;
        this.idIncident = idIncident;
        this.employeeId = employeeId;
        this.reservationId = reservationId;
        this.date = date;
        this.read = read;
        this.comment = comment;
    }

    public int getId() {
        return id;
    }

    public Notification setId(int id) {
        this.id = id;
        return this;
    }

    public int getIdIncident() {
        return idIncident;
    }

    public Notification setIdIncident(int idIncident) {
        this.idIncident = idIncident;
        return this;
    }

    public long getEmployeeId() {
        return employeeId;
    }

    public Notification setEmployeeId(long employeeId) {
        this.employeeId = employeeId;
        return this;
    }

    public int getReservationId() {
        return reservationId;
    }

    public Notification setReservationId(int reservationId) {
        this.reservationId = reservationId;
        return this;
    }

    public LocalDate getDate() {
        return date;
    }

    public Notification setDate(LocalDate date) {
        this.date = date;
        return this;
    }

    public boolean isRead() {
        return read;
    }

    public Notification setRead(boolean read) {
        this.read = read;
        return this;
    }

    public String getComment() {
        return comment;
    }

    public Notification setComment(String comment) {
        this.comment = comment;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Notification that = (Notification) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", idIncident=" + idIncident +
                ", employeeId=" + employeeId +
                ", reservationId=" + reservationId +
                ", date=" + date +
                ", read=" + read +
                ", comment='" + comment + '\'' +
                '}';
    }
}
