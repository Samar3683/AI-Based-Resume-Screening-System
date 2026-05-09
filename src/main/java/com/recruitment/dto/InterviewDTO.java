package com.recruitment.dto;

import java.time.LocalDateTime;

/**
 * Interview Data Transfer Object
 * Immutable representation of interview data for presentation layer
 */
public class InterviewDTO {
    private final Long id;
    private final Long candidateId;
    private final Long jobId;
    private final String candidateName;
    private final String jobTitle;
    private final LocalDateTime scheduledDateTime;
    private final String interviewType;
    private final String status;
    private final String notes;
    private final String interviewerName;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public InterviewDTO(Long id, Long candidateId, Long jobId, String candidateName, 
                       String jobTitle, LocalDateTime scheduledDateTime, String interviewType, 
                       String status, String notes, String interviewerName, 
                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.candidateName = candidateName;
        this.jobTitle = jobTitle;
        this.scheduledDateTime = scheduledDateTime;
        this.interviewType = interviewType;
        this.status = status;
        this.notes = notes;
        this.interviewerName = interviewerName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters
    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public Long getJobId() { return jobId; }
    public String getCandidateName() { return candidateName; }
    public String getJobTitle() { return jobTitle; }
    public LocalDateTime getScheduledDateTime() { return scheduledDateTime; }
    public String getInterviewType() { return interviewType; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }
    public String getInterviewerName() { return interviewerName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public String toString() {
        return "InterviewDTO{" +
                "id=" + id +
                ", candidateId=" + candidateId +
                ", jobId=" + jobId +
                ", candidateName='" + candidateName + '\'' +
                ", jobTitle='" + jobTitle + '\'' +
                ", scheduledDateTime=" + scheduledDateTime +
                ", interviewType='" + interviewType + '\'' +
                ", status='" + status + '\'' +
                ", interviewerName='" + interviewerName + '\'' +
                '}';
    }
}