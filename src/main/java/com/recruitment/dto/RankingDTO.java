package com.recruitment.dto;

import java.time.LocalDateTime;

/**
 * Ranking Data Transfer Object
 * Immutable DTO for candidate ranking results
 */
public class RankingDTO {
    private final Long id;
    private final Long candidateId;
    private final Long jobId;
    private final String candidateName;
    private final String jobTitle;
    private final double score;
    private final String strategy;
    private final LocalDateTime createdAt;

    public RankingDTO(Long id, Long candidateId, Long jobId, String candidateName,
                     String jobTitle, double score, String strategy, LocalDateTime createdAt) {
        this.id = id;
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.candidateName = candidateName;
        this.jobTitle = jobTitle;
        this.score = score;
        this.strategy = strategy;
        this.createdAt = createdAt;
    }

    // Getters only - immutable DTO
    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public Long getJobId() { return jobId; }
    public String getCandidateName() { return candidateName; }
    public String getJobTitle() { return jobTitle; }
    public double getScore() { return score; }
    public String getStrategy() { return strategy; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return "RankingDTO{" +
                "candidateName='" + candidateName + '\'' +
                ", jobTitle='" + jobTitle + '\'' +
                ", score=" + score +
                ", strategy='" + strategy + '\'' +
                '}';
    }
}