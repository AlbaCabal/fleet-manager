package com.company.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

public class Employee extends Person implements Serializable {
    private long id;
    private long currentPositionId;    // job_position.id
    private long currentCategoryId;   // job_category.id
    private String corporateEmail;
    private String personalEmail;
    private String phone;
    private String address;
    private String socialSecurityNumber;
    private Date birthDate;
    private LocalDate startDate;
    private LocalDate endDate;              // null while the employee is still active
    private String employmentStatus;

    public Employee() { }

    public Employee(String nationalId, String name, String lastNames, long id, long currentPositionId, long currentCategoryId, String corporateEmail, String personalEmail, String phone, String address, String socialSecurityNumber, Date birthDate, LocalDate startDate, LocalDate endDate, String employmentStatus) {
        super(nationalId, name, lastNames);
        this.id = id;
        this.currentPositionId = currentPositionId;
        this.currentCategoryId = currentCategoryId;
        this.corporateEmail = corporateEmail;
        this.personalEmail = personalEmail;
        this.phone = phone;
        this.address = address;
        this.socialSecurityNumber = socialSecurityNumber;
        this.birthDate = birthDate;
        this.startDate = startDate;
        this.endDate = endDate;
        this.employmentStatus = employmentStatus;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCurrentPositionId() {
        return currentPositionId;
    }

    public void setCurrentPositionId(long currentPositionId) {
        this.currentPositionId = currentPositionId;
    }

    public long getCurrentCategoryId() {
        return currentCategoryId;
    }

    public void setCurrentCategoryId(long currentCategoryId) {
        this.currentCategoryId = currentCategoryId;
    }

    public String getCorporateEmail() {
        return corporateEmail;
    }

    public void setCorporateEmail(String corporateEmail) {
        this.corporateEmail = corporateEmail;
    }

    public String getPersonalEmail() {
        return personalEmail;
    }

    public void setPersonalEmail(String personalEmail) {
        this.personalEmail = personalEmail;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getSocialSecurityNumber() {
        return socialSecurityNumber;
    }

    public void setSocialSecurityNumber(String socialSecurityNumber) {
        this.socialSecurityNumber = socialSecurityNumber;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(String employmentStatus) {
        this.employmentStatus = employmentStatus;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "id=" + id +
                ", currentPositionId=" + currentPositionId +
                ", currentCategoryId=" + currentCategoryId +
                ", corporateEmail='" + corporateEmail + '\'' +
                ", personalEmail='" + personalEmail + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", socialSecurityNumber='" + socialSecurityNumber + '\'' +
                ", birthDate=" + birthDate +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", employmentStatus='" + employmentStatus + '\'' +
                ", nationalId='" + nationalId + '\'' +
                ", name='" + name + '\'' +
                ", surnames='" + surnames + '\'' +
                '}';
    }
}