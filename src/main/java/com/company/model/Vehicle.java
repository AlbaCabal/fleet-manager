package com.company.model;

import java.util.Objects;

public class Vehicle {
    private String licensePlate;
    private String model;
    private int kilometers;
    private int seats;
    private String fuelType;
    private String availability;
    private String transmissionType;
    private long officeId;

    public Vehicle(){ }

    public Vehicle(String licensePlate, String model, int kilometers, int seats, String fuelType, String availability, String transmissionType, long officeId) {
        this.licensePlate = licensePlate;
        this.model = model;
        this.kilometers = kilometers;
        this.seats = seats;
        this.fuelType = fuelType;
        this.availability = availability;
        this.transmissionType = transmissionType;
        this.officeId = officeId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public Vehicle setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
        return this;
    }

    public String getModel() {
        return model;
    }

    public Vehicle setModel(String model) {
        this.model = model;
        return this;
    }

    public int getKilometers() {
        return kilometers;
    }

    public Vehicle setKilometers(int kilometers) {
        this.kilometers = kilometers;
        return this;
    }

    public int getSeats() {
        return seats;
    }

    public Vehicle setSeats(int seats) {
        this.seats = seats;
        return this;
    }

    public String getFuelType() {
        return fuelType;
    }

    public Vehicle setFuelType(String fuelType) {
        this.fuelType = fuelType;
        return this;
    }

    public String getAvailability() {
        return availability;
    }

    public Vehicle setAvailability(String availability) {
        this.availability = availability;
        return this;
    }

    public String getTransmissionType() {
        return transmissionType;
    }

    public Vehicle setTransmissionType(String transmissionType) {
        this.transmissionType = transmissionType;
        return this;
    }

    public long getOfficeId() {
        return officeId;
    }

    public Vehicle setOfficeId(long officeId) {
        this.officeId = officeId;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle vehicle = (Vehicle) o;
        return Objects.equals(licensePlate, vehicle.licensePlate);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(licensePlate);
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "licensePlate='" + licensePlate + '\'' +
                ", model='" + model + '\'' +
                ", kilometers=" + kilometers +
                ", seats=" + seats +
                ", fuelType='" + fuelType + '\'' +
                ", availability='" + availability + '\'' +
                ", transmissionType='" + transmissionType + '\'' +
                ", officeId=" + officeId +
                '}';
    }
}
