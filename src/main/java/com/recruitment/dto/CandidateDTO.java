package com.recruitment.dto;

import java.time.LocalDateTime;

/**
 * Candidate Data Transfer Object
 * Immutable DTO for clean layer communication
 */
public class CandidateDTO {
    private final Long id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String education;
    private final Integer yearsExperience;
    private final String currentPosition;
    private final String skills;
    private final String location;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final boolean active;

    public CandidateDTO(Long id, String fullName, String email, String phone, 
                       String education, Integer yearsExperience, String currentPosition,
                       String skills, String location, LocalDateTime createdAt, 
                       LocalDateTime updatedAt, boolean active) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.education = education;
        this.yearsExperience = yearsExperience;
        this.currentPosition = currentPosition;
        this.skills = skills;
        this.location = location;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.active = active;
    }

    // Getters only - immutable DTO
    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getEducation() { return education; }
    public Integer getYearsExperience() { return yearsExperience; }
    public String getCurrentPosition() { return currentPosition; }
    public String getSkills() { return skills; }
    public String getLocation() { return location; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return "CandidateDTO{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", yearsExperience=" + yearsExperience +
                '}';
    }
}