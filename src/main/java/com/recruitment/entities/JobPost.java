package com.recruitment.entities;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JobPost entity representing job openings
 * Follows single responsibility principle
 */
public class JobPost {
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
    private boolean active;

    public JobPost() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.active = true;
    }

    public JobPost(String title, String description, String requiredSkills, Integer minimumExperience) {
        this();
        this.title = title;
        this.description = description;
        this.requiredSkills = requiredSkills;
        this.minimumExperience = minimumExperience;
    }

    // Getters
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

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDepartment(String department) { this.department = department; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }
    public void setMinimumExperience(Integer minimumExperience) { this.minimumExperience = minimumExperience; }
    public void setLocation(String location) { this.location = location; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }
    public void setSalaryRange(String salaryRange) { this.salaryRange = salaryRange; }
    public void setPostedBy(Long postedBy) { this.postedBy = postedBy; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setActive(boolean active) { this.active = active; }

    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        JobPost jobPost = (JobPost) o;
        return Objects.equals(id, jobPost.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "JobPost{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", minimumExperience=" + minimumExperience +
                ", active=" + active +
                '}';
    }
}