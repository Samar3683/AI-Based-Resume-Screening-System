package com.recruitment.entities;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Candidate entity representing job applicants
 * Maintains single responsibility and proper encapsulation
 */
public class Candidate {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String education;
    private Integer yearsExperience;
    private String currentPosition;
    private String skills;
    private String location;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean active;

    public Candidate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.active = true;
    }

    public Candidate(String fullName, String email, String phone) {
        this();
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    // Getters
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

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEducation(String education) { this.education = education; }
    public void setYearsExperience(Integer yearsExperience) { this.yearsExperience = yearsExperience; }
    public void setCurrentPosition(String currentPosition) { this.currentPosition = currentPosition; }
    public void setSkills(String skills) { this.skills = skills; }
    public void setLocation(String location) { this.location = location; }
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
        Candidate candidate = (Candidate) o;
        return Objects.equals(id, candidate.id) && Objects.equals(email, candidate.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    @Override
    public String toString() {
        return "Candidate{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", yearsExperience=" + yearsExperience +
                '}';
    }
}