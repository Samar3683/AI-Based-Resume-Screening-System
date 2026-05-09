package com.recruitment.dto;

import java.util.List;

/**
 * Dashboard Data Transfer Object
 * Contains analytics and summary data for the dashboard view
 */
public class DashboardDTO {
    private final int totalCandidates;
    private final int totalActiveJobs;
    private final int totalInterviews;
    private final int pendingInterviews;
    private final int completedInterviews;
    private final int newCandidatesThisMonth;
    private final int newJobsThisMonth;
    private final double averageCandidateScore;
    private final List<JobSummaryDTO> topJobs;
    private final List<CandidateRankingDTO> topCandidates;
    private final List<InterviewSummaryDTO> upcomingInterviews;

    public DashboardDTO(int totalCandidates, int totalActiveJobs, int totalInterviews,
                       int pendingInterviews, int completedInterviews, int newCandidatesThisMonth,
                       int newJobsThisMonth, double averageCandidateScore,
                       List<JobSummaryDTO> topJobs, List<CandidateRankingDTO> topCandidates,
                       List<InterviewSummaryDTO> upcomingInterviews) {
        this.totalCandidates = totalCandidates;
        this.totalActiveJobs = totalActiveJobs;
        this.totalInterviews = totalInterviews;
        this.pendingInterviews = pendingInterviews;
        this.completedInterviews = completedInterviews;
        this.newCandidatesThisMonth = newCandidatesThisMonth;
        this.newJobsThisMonth = newJobsThisMonth;
        this.averageCandidateScore = averageCandidateScore;
        this.topJobs = topJobs;
        this.topCandidates = topCandidates;
        this.upcomingInterviews = upcomingInterviews;
    }

    // Getters
    public int getTotalCandidates() { return totalCandidates; }
    public int getTotalActiveJobs() { return totalActiveJobs; }
    public int getTotalInterviews() { return totalInterviews; }
    public int getPendingInterviews() { return pendingInterviews; }
    public int getCompletedInterviews() { return completedInterviews; }
    public int getNewCandidatesThisMonth() { return newCandidatesThisMonth; }
    public int getNewJobsThisMonth() { return newJobsThisMonth; }
    public double getAverageCandidateScore() { return averageCandidateScore; }
    public List<JobSummaryDTO> getTopJobs() { return topJobs; }
    public List<CandidateRankingDTO> getTopCandidates() { return topCandidates; }
    public List<InterviewSummaryDTO> getUpcomingInterviews() { return upcomingInterviews; }

    // Inner DTOs for dashboard components
    public static class JobSummaryDTO {
        private final Long jobId;
        private final String title;
        private final int candidateCount;
        private final double averageScore;

        public JobSummaryDTO(Long jobId, String title, int candidateCount, double averageScore) {
            this.jobId = jobId;
            this.title = title;
            this.candidateCount = candidateCount;
            this.averageScore = averageScore;
        }

        public Long getJobId() { return jobId; }
        public String getTitle() { return title; }
        public int getCandidateCount() { return candidateCount; }
        public double getAverageScore() { return averageScore; }
    }

    public static class CandidateRankingDTO {
        private final Long candidateId;
        private final String name;
        private final String currentPosition;
        private final double averageScore;

        public CandidateRankingDTO(Long candidateId, String name, String currentPosition, double averageScore) {
            this.candidateId = candidateId;
            this.name = name;
            this.currentPosition = currentPosition;
            this.averageScore = averageScore;
        }

        public Long getCandidateId() { return candidateId; }
        public String getName() { return name; }
        public String getCurrentPosition() { return currentPosition; }
        public double getAverageScore() { return averageScore; }
    }

    public static class InterviewSummaryDTO {
        private final Long interviewId;
        private final String candidateName;
        private final String jobTitle;
        private final String scheduledDate;
        private final String status;

        public InterviewSummaryDTO(Long interviewId, String candidateName, String jobTitle, 
                                 String scheduledDate, String status) {
            this.interviewId = interviewId;
            this.candidateName = candidateName;
            this.jobTitle = jobTitle;
            this.scheduledDate = scheduledDate;
            this.status = status;
        }

        public Long getInterviewId() { return interviewId; }
        public String getCandidateName() { return candidateName; }
        public String getJobTitle() { return jobTitle; }
        public String getScheduledDate() { return scheduledDate; }
        public String getStatus() { return status; }
    }
}