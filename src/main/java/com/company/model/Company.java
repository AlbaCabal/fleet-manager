package com.company.model;

import java.io.Serializable;
import java.util.Objects;

public class Company extends BaseEntity implements Serializable {
    private String legalName;
    private String tradeName;
    private String legalForm;
    private String taxId; // natural identifier (tax id)
    private String taxAddress;
    private String phone;
    private String email;

    public Company() { }

    public Company(long id, String legalName, String tradeName, String legalForm,
                   String taxId, String taxAddress, String phone, String email) {
        this.id = id;
        this.legalName = legalName;
        this.tradeName = tradeName;
        this.legalForm = legalForm;
        this.taxId = taxId;
        this.taxAddress = taxAddress;
        this.phone = phone;
        this.email = email;
    }


    public String getLegalName() { return legalName; }
    public void setLegalName(String legalName) { this.legalName = legalName; }

    public String getTradeName() { return tradeName; }
    public void setTradeName(String tradeName) { this.tradeName = tradeName; }

    public String getLegalForm() { return legalForm; }
    public void setLegalForm(String legalForm) { this.legalForm = legalForm; }

    public String getTaxId() { return taxId;  }
    public void setTaxId(String taxId) { this.taxId = taxId;  }

    public String getTaxAddress() { return taxAddress; }
    public void setTaxAddress(String taxAddress) { this.taxAddress = taxAddress; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Company)) return false;
        Company company = (Company) o;
        return Objects.equals(taxId, company.taxId);
    }

    @Override
    public int hashCode() { return Objects.hash(taxId); }

    @Override
    public String toString() {
        return "Company{" +
                "id=" + id +
                ", legalName='" + legalName + '\'' +
                ", tradeName='" + tradeName + '\'' +
                ", legalForm='" + legalForm + '\'' +
                ", taxId='" + taxId + '\'' +
                ", taxAddress='" + taxAddress + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                '}';
    }

    
}