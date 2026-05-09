package com.recruitment.entities;

import java.util.Objects;

/**
 * Skill entity representing technical skills
 * Simple entity following single responsibility
 */
public class Skill {
    private Long id;
    private String skillName;
    private String category;
    private String description;
    private boolean active;

    public Skill() {
        this.active = true;
    }

    public Skill(String skillName, String category) {
        this();
        this.skillName = skillName;
        this.category = category;
    }

    // Getters
    public Long getId() { return id; }
    public String getSkillName() { return skillName; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Skill skill = (Skill) o;
        return Objects.equals(id, skill.id) && Objects.equals(skillName, skill.skillName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, skillName);
    }

    @Override
    public String toString() {
        return "Skill{" +
                "id=" + id +
                ", skillName='" + skillName + '\'' +
                ", category='" + category + '\'' +
                '}';
    }
}