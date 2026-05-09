package com.recruitment.facade;

import com.recruitment.dto.*;
import java.util.List;

/**
 * Recruitment Facade interface
 * Provides unified access to all recruitment system operations
 */
public interface RecruitmentFacade {
    
    // Authentication Operations
    UserDTO login(String username, String password);
    void logout(Long userId);
    UserDTO createUser(String username, String password, String role);
    boolean changePassword(Long userId, String currentPassword, String newPassword);
    
    // Candidate Management
    CandidateDTO createCandidate(CandidateDTO candidateDTO);
    CandidateDTO updateCandidate(CandidateDTO candidateDTO);
    CandidateDTO getCandidateById(Long candidateId);
    List<CandidateDTO> getAllCandidates();
    List<CandidateDTO> searchCandidates(String searchTerm);
    boolean deleteCandidate(Long candidateId);
    
    // Resume Processing
    boolean uploadResume(Long candidateId, String filePath, String fileName);
    String extractResumeText(String filePath);
    List<String> extractSkills(String resumeText);
    
    // Job Management
    JobDTO createJob(JobDTO jobDTO);
    JobDTO updateJob(JobDTO jobDTO);
    JobDTO getJobById(Long jobId);
    List<JobDTO> getAllActiveJobs();
    boolean deleteJob(Long jobId);
    
    // Ranking and Matching
    List<RankingDTO> rankCandidatesForJob(Long jobId, String strategy);
    List<RankingDTO> findMatchingCandidates(Long jobId, double minScore);
    
    // Interview Management
    InterviewDTO scheduleInterview(Long candidateId, Long jobId, String dateTime, String type);
    List<InterviewDTO> getInterviewsForCandidate(Long candidateId);
    List<InterviewDTO> getInterviewsForJob(Long jobId);
    boolean updateInterviewStatus(Long interviewId, String status);
    
    // Reporting
    String generateRankingReport(Long jobId);
    String generateCandidateReport(Long candidateId);
    DashboardDTO getDashboardAnalytics();
    
    // System Operations
    boolean validateEmail(String email);
    boolean validatePassword(String password);
    List<String> getSupportedFileFormats();
}