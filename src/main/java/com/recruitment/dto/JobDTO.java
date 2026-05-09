package com.recruitment.dto;

import java.time.LocalDateTime;

/**
 * Job Data Transfer Object
 * Immutable DTO for job-related data transfer
 */
public class JobDTO {
    private final Long id;
    private final String title;
    private final String description;
    private final String department;
    private final String requiredSkills;
    private final Integer minimumExperience;
    private final String location;
    private final String employmentType;
    private final String salaryRange;
    private final Long postedBy;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final boolean active;

    public JobDTO(Long id, String title, String description, String department, String requiredSkills,
                  Integer minimumExperience, String location, String employmentType,
                  String salaryRange, Long postedBy, LocalDateTime createdAt, 
                  LocalDateTime updatedAt, boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.department = department;
        this.requiredSkills = requiredSkills;
        this.minimumExperience = minimumExperience;
        this.location = location;
        this.employmentType = employmentType;
        this.salaryRange = salaryRange;
        this.postedBy = postedBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.active = active;
    }

    // Getters only - immutable DTO
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDepartment() { return department; }
    public String getRequiredSkills() { return requiredSkills; }
    public Integer getMinimumExperience() { return minimumExperience; }
    public String getLocation() { return location; }
    public String getEmploymentType() { return employmentType; }
    public String getSalaryRange() { return salaryRange; }
    public Long getPostedBy() { return postedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return "JobDTO{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", minimumExperience=" + minimumExperience +
                ", active=" + active +
                '}';
    }
}