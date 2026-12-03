package com.company.model;

import java.io.Serializable;
import java.util.Objects;

public class Person implements Serializable {
    protected String nationalId;
    protected String name;
    protected String surnames;


    public Person() { }

    public Person(String nationalId, String name, String surnames) {
        this.nationalId = nationalId;
        this.name = name;
        this.surnames = surnames;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurnames() { return surnames; }
    public void setSurnames(String surnames) { this.surnames = surnames; }

    public String getNationalId() { return nationalId; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person person = (Person) o;
        return Objects.equals(nationalId, person.nationalId);
    }

    @Override
    public int hashCode() { return Objects.hash(nationalId); }

    @Override
    public String toString() {
        return "Person{name='" + name + '\'' +
                ", surnames='" + surnames + '\'' +
                ", nationalId='" + nationalId + '\'' +
                '}';
    }
}