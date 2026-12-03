package com.company.model;

import java.io.Serializable;
import java.util.Objects;

public class JobPosition extends BaseEntity implements Serializable {
    private long officeId;
    private long departmentId;
    private long jobCategoryReference;  // job_category.id
    private String name;
    private String jobDescription;
    private String workSchedule;
    private String workMode;
    private boolean active;

    public JobPosition() { }

    public JobPosition(long id, long officeId, boolean active, String workMode, String workSchedule, String jobDescription, String name, long jobCategoryReference, long departmentId) {
        super(id);
        this.officeId = officeId;
        this.active = active;
        this.workMode = workMode;
        this.workSchedule = workSchedule;
        this.jobDescription = jobDescription;
        this.name = name;
        this.jobCategoryReference = jobCategoryReference;
        this.departmentId = departmentId;
    }

    public long getOfficeId() {
        return officeId;
    }

    public void setOfficeId(long officeId) {
        this.officeId = officeId;
    }

    public long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(long departmentId) {
        this.departmentId = departmentId;
    }

    public long getJobCategoryReference() {
        return jobCategoryReference;
    }

    public void setJobCategoryReference(long jobCategoryReference) {
        this.jobCategoryReference = jobCategoryReference;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getWorkSchedule() {
        return workSchedule;
    }

    public void setWorkSchedule(String work_schedule) {
        this.workSchedule = workSchedule;
    }

    public String getWorkMode() {
        return workMode;
    }

    public void setWorkMode(String work_mode) {
        this.workMode = work_mode;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "JobPosition{" +
                "officeId=" + officeId +
                ", departmentId=" + departmentId +
                ", jobCategoryReference=" + jobCategoryReference +
                ", name='" + name + '\'' +
                ", jobDescription='" + jobDescription + '\'' +
                ", work_schedule='" + workSchedule + '\'' +
                ", work_mode='" + workMode + '\'' +
                ", active=" + active +
                ", id=" + id +
                '}';
    }
}