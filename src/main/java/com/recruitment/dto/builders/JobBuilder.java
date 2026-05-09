package com.recruitment.dto.builders;

import com.recruitment.dto.JobDTO;
import java.time.LocalDateTime;

/**
 * Builder for JobDTO to make it easier to create instances
 */
public class JobBuilder {
    private Long id;
    private String title;
    private String description;
    private String department;
    private String requiredSkills;
    private Integer minimumExperience;
    private String location;
    private String employmentType;
    private String salaryRange;
    private Long postedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean active = true;

    public JobBuilder setId(Long id) {
        this.id = id;
        return this;
    }

    public JobBuilder setTitle(String title) {
        this.title = title;
        return this;
    }

    public JobBuilder setDescription(String description) {
        this.description = description;
        return this;
    }

    public JobBuilder setDepartment(String department) {
        this.department = department;
        return this;
    }

    public JobBuilder setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
        return this;
    }

    public JobBuilder setMinimumExperience(Integer minimumExperience) {
        this.minimumExperience = minimumExperience;
        return this;
    }

    public JobBuilder setLocation(String location) {
        this.location = location;
        return this;
    }

    public JobBuilder setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
        return this;
    }

    public JobBuilder setSalaryRange(String salaryRange) {
        this.salaryRange = salaryRange;
        return this;
    }

    public JobBuilder setPostedBy(Long postedBy) {
        this.postedBy = postedBy;
        return this;
    }

    public JobBuilder setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public JobBuilder setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public JobBuilder setActive(boolean active) {
        this.active = active;
        return this;
    }

    public JobDTO build() {
        return new JobDTO(
            id, title, description, department, requiredSkills, minimumExperience,
            location, employmentType, salaryRange, postedBy, createdAt, updatedAt, active
        );
    }
}