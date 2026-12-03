package com.company.model;

public class Location {
    protected String street;
    protected String number;
    protected String postalCode;
    protected String city;
    protected String province;

    public Location() { }

    public Location(String street, String number, String postalCode, String city, String province) {
        this.street = street;
        this.number = number;
        this.postalCode = postalCode;
        this.city = city;
        this.province = province;
    }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public String getPostalCode() { return postalCode;  }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode;   }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    @Override
    public String toString() {
        return "Location{" +
                "street='" + street + '\'' +
                ", number='" + number + '\'' +
                ", postalCode='" + postalCode + '\'' +
                ", city='" + city + '\'' +
                ", province='" + province + '\'' +
                '}';
    }


}