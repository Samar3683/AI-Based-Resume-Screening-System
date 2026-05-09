package com.recruitment.dto.builders;

import com.recruitment.dto.CandidateDTO;
import java.time.LocalDateTime;

/**
 * Builder for CandidateDTO to make it easier to create instances
 */
public class CandidateBuilder {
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
    private boolean active = true;

    public CandidateBuilder setId(Long id) {
        this.id = id;
        return this;
    }

    public CandidateBuilder setFullName(String fullName) {
        this.fullName = fullName;
        return this;
    }

    public CandidateBuilder setEmail(String email) {
        this.email = email;
        return this;
    }

    public CandidateBuilder setPhone(String phone) {
        this.phone = phone;
        return this;
    }

    public CandidateBuilder setEducation(String education) {
        this.education = education;
        return this;
    }

    public CandidateBuilder setYearsExperience(Integer yearsExperience) {
        this.yearsExperience = yearsExperience;
        return this;
    }

    public CandidateBuilder setCurrentPosition(String currentPosition) {
        this.currentPosition = currentPosition;
        return this;
    }

    public CandidateBuilder setSkills(String skills) {
        this.skills = skills;
        return this;
    }

    public CandidateBuilder setLocation(String location) {
        this.location = location;
        return this;
    }

    public CandidateBuilder setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public CandidateBuilder setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public CandidateBuilder setActive(boolean active) {
        this.active = active;
        return this;
    }

    public CandidateDTO build() {
        return new CandidateDTO(
            id, fullName, email, phone, education, yearsExperience,
            currentPosition, skills, location, createdAt, updatedAt, active
        );
    }
}