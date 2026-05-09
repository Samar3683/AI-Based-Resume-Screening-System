package com.recruitment.dto;

import java.time.LocalDateTime;

/**
 * User Data Transfer Object
 * Immutable DTO for transferring user data between layers
 */
public class UserDTO {
    private final Long id;
    private final String username;
    private final String role;
    private final LocalDateTime createdAt;
    private final boolean active;

    public UserDTO(Long id, String username, String role, LocalDateTime createdAt, boolean active) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.createdAt = createdAt;
        this.active = active;
    }

    // Getters only - immutable DTO
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return "UserDTO{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", active=" + active +
                '}';
    }
}