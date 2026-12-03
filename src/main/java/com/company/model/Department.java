package com.company.model;

import java.io.Serializable;
import java.util.Objects;

public class Department extends BaseEntity implements Serializable {
    private long companyId;
    private String code;
    private String name;
    private String description;

    public Department() { }

    public Department(long id, long companyId, String code, String name, String description) {
        this.id = id;
        this.companyId = companyId;
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public long getCompanyId() { return companyId; }
    public void setCompanyId(long companyId) { this.companyId = companyId; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Department)) return false;
        Department that = (Department) o;
        return id == that.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", companyId=" + companyId +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}