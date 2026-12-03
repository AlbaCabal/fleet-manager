package com.company.model;

import java.io.Serializable;
import java.util.Objects;

public class Office extends Location implements Serializable {
    private long id;           
    private long companyId;
    private String type;
    private String contactEmail;

    public Office() { }

    public Office(long id, long companyId, String type, String contactEmail,
                  String street, String number, String cp, String city, String province) {
        super(street, number, cp, city, province);
        this.id = id;
        this.companyId = companyId;
        this.type = type;
        this.contactEmail = contactEmail;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCompanyId() { return companyId; }
    public void setCompanyId(long companyId) { this.companyId = companyId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Office)) return false;
        Office office = (Office) o;
        return id == office.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Office{" +
                "id=" + id +
                ", companyId=" + companyId +
                ", type='" + type + '\'' +
                ", contactEmail='" + contactEmail + '\'' +
                ", street='" + street + '\'' +
                ", number='" + number + '\'' +
                ", postalCode='" + postalCode + '\'' +
                ", city='" + city + '\'' +
                ", province='" + province + '\'' +
                '}';
    }
}