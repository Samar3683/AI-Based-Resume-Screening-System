package com.recruitment.entities;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Interview entity representing scheduled interviews
 * Follows clean entity design principles
 */
public class Interview {
    private Long id;
    private Long candidateId;
    private Long jobId;
    private LocalDateTime scheduledDateTime;
    private String status;
    private String interviewType;
    private String location;
    private String notes;
    private String interviewerName;
    private Long interviewerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean active;

    public Interview() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = "SCHEDULED";
        this.active = true;
    }

    public Interview(Long candidateId, Long jobId, LocalDateTime scheduledDateTime, String interviewType) {
        this();
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.scheduledDateTime = scheduledDateTime;
        this.interviewType = interviewType;
    }

    // Getters
    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public Long getJobId() { return jobId; }
    public LocalDateTime getScheduledDateTime() { return scheduledDateTime; }
    public String getStatus() { return status; }
    public String getInterviewType() { return interviewType; }
    public String getLocation() { return location; }
    public String getNotes() { return notes; }
    public String getInterviewerName() { return interviewerName; }
    public Long getInterviewerId() { return interviewerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public boolean isActive() { return active; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }
    public void setScheduledDateTime(LocalDateTime scheduledDateTime) { this.scheduledDateTime = scheduledDateTime; }
    public void setStatus(String status) { this.status = status; }
    public void setInterviewType(String interviewType) { this.interviewType = interviewType; }
    public void setLocation(String location) { this.location = location; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }
    public void setInterviewerId(Long interviewerId) { this.interviewerId = interviewerId; }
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
        Interview interview = (Interview) o;
        return Objects.equals(id, interview.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Interview{" +
                "id=" + id +
                ", candidateId=" + candidateId +
                ", jobId=" + jobId +
                ", scheduledDateTime=" + scheduledDateTime +
                ", status='" + status + '\'' +
                '}';
    }
}