package com.recruitment.dto;

import java.time.LocalDateTime;

/**
 * Resume Data Transfer Object
 * Immutable representation of resume data for presentation layer
 */
public class ResumeDTO {
    private final Long id;
    private final Long candidateId;
    private final String candidateName;
    private final String fileName;
    private final String filePath;
    private final String extractedText;
    private final String extractedSkills;
    private final LocalDateTime uploadedAt;
    private final LocalDateTime updatedAt;
    private final boolean active;

    public ResumeDTO(Long id, Long candidateId, String candidateName, String fileName, 
                    String filePath, String extractedText, String extractedSkills,
                    LocalDateTime uploadedAt, LocalDateTime updatedAt, boolean active) {
        this.id = id;
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.fileName = fileName;
        this.filePath = filePath;
        this.extractedText = extractedText;
        this.extractedSkills = extractedSkills;
        this.uploadedAt = uploadedAt;
        this.updatedAt = updatedAt;
        this.active = active;
    }

    // Getters
    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public String getCandidateName() { return candidateName; }
    public String getFileName() { return fileName; }
    public String getFilePath() { return filePath; }
    public String getExtractedText() { return extractedText; }
    public String getExtractedSkills() { return extractedSkills; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return "ResumeDTO{" +
                "id=" + id +
                ", candidateId=" + candidateId +
                ", candidateName='" + candidateName + '\'' +
                ", fileName='" + fileName + '\'' +
                ", uploadedAt=" + uploadedAt +
                ", active=" + active +
                '}';
    }
}