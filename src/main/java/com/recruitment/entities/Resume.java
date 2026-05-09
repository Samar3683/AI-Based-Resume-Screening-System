package com.recruitment.entities;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Resume entity representing uploaded resume files
 * Maintains clean separation of concerns
 */
public class Resume {
    private Long id;
    private Long candidateId;
    private String fileName;
    private String filePath;
    private String extractedText;
    private String extractedSkills;
    private String fileType;
    private Long fileSize;
    private LocalDateTime uploadedAt;
    private LocalDateTime updatedAt;
    private boolean processed;
    private boolean active;

    public Resume() {
        this.uploadedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.processed = false;
        this.active = true;
    }

    public Resume(Long candidateId, String fileName, String filePath, String fileType, Long fileSize) {
        this();
        this.candidateId = candidateId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileType = fileType;
        this.fileSize = fileSize;
    }

    // Getters
    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public String getFileName() { return fileName; }
    public String getFilePath() { return filePath; }
    public String getExtractedText() { return extractedText; }
    public String getExtractedSkills() { return extractedSkills; }
    public String getFileType() { return fileType; }
    public Long getFileSize() { return fileSize; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public boolean isProcessed() { return processed; }
    public boolean isActive() { return active; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }
    public void setExtractedSkills(String extractedSkills) { this.extractedSkills = extractedSkills; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setProcessed(boolean processed) { this.processed = processed; }
    public void setActive(boolean active) { this.active = active; }

    public void markAsProcessed() {
        this.processed = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Resume resume = (Resume) o;
        return Objects.equals(id, resume.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Resume{" +
                "id=" + id +
                ", candidateId=" + candidateId +
                ", fileName='" + fileName + '\'' +
                ", processed=" + processed +
                '}';
    }
}