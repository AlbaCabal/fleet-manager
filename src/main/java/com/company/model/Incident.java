package com.company.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Incident {
    private int id;
    private String vehicleLicensePlate;
    private String type;
    private BigDecimal cost;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate expectedEndDate;

    public Incident() {
    }

    public Incident(int id, String vehicleLicensePlate, String type, BigDecimal cost, String description, LocalDate startDate, LocalDate endDate, LocalDate expectedEndDate) {
        this.id = id;
        this.vehicleLicensePlate = vehicleLicensePlate;
        this.type = type;
        this.cost = cost;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.expectedEndDate = expectedEndDate;
    }

    public int getId() {
        return id;
    }

    public Incident setId(int id) {
        this.id = id;
        return this;
    }

    public String getVehicleLicensePlate() {
        return vehicleLicensePlate;
    }

    public Incident setVehicleLicensePlate(String vehicleLicensePlate) {
        this.vehicleLicensePlate = vehicleLicensePlate;
        return this;
    }

    public String getType() {
        return type;
    }

    public Incident setType(String type) {
        this.type = type;
        return this;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public Incident setCost(BigDecimal cost) {
        this.cost = cost;
        return this;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public Incident setStartDate(LocalDate startDate) {
        this.startDate = startDate;
        return this;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Incident setEndDate(LocalDate endDate) {
        this.endDate = endDate;
        return this;
    }

    public LocalDate getExpectedEndDate() {
        return expectedEndDate;
    }

    public Incident setExpectedEndDate(LocalDate expectedEndDate) {
        this.expectedEndDate = expectedEndDate;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Incident setDescription(String description) {
        this.description = description;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Incident that = (Incident) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Incident{" +
                "id=" + id +
                ", vehicleLicensePlate='" + vehicleLicensePlate + '\'' +
                ", type='" + type + '\'' +
                ", cost=" + cost +
                ", description='" + description + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", expectedEndDate=" + expectedEndDate +
                '}';
    }
}
