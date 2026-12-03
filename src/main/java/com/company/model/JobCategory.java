package com.company.model;

import java.io.Serializable;
import java.util.Objects;

public class JobCategory extends BaseEntity implements Serializable {
    private long companyId;
    private String agreement;
    private String professionalGroup;
    private String level;       
    private String description;

    public JobCategory() { }

    public JobCategory(long id, long companyId, String agreement, String professionalGroup,
                       String level, String description) {
        this.id = id;
        this.companyId = companyId;
        this.agreement = agreement;
        this.professionalGroup = professionalGroup;
        this.level = level;
        this.description = description;
    }


    public long getCompanyId() { return companyId; }
    public void setCompanyId(long companyId) { this.companyId = companyId; }

    public String getAgreement() { return agreement; }
    public void setAgreement(String agreement) { this.agreement = agreement; }

    public String getProfessionalGroup() { return professionalGroup; }
    public void setProfessionalGroup(String professionalGroup) { this.professionalGroup = professionalGroup; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JobCategory)) return false;
        JobCategory that = (JobCategory) o;
        return id == that.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "JobCategory{" +
                "id=" + id +
                ", companyId=" + companyId +
                ", agreement='" + agreement + '\'' +
                ", professionalGroup='" + professionalGroup + '\'' +
                ", level='" + level + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
