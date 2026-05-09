package com.recruitment.business.interfaces;

import com.recruitment.dto.InterviewDTO;
import java.util.List;

/**
 * Interview Service interface
 * Defines business operations for interview management
 */
public interface InterviewService {
    
    /**
     * Schedule a new interview
     * @param candidateId Candidate ID
     * @param jobId Job ID
     * @param dateTime Interview date and time (ISO format)
     * @param type Interview type (PHONE, VIDEO, IN_PERSON)
     * @return Scheduled InterviewDTO, null if scheduling failed
     */
    InterviewDTO scheduleInterview(Long candidateId, Long jobId, String dateTime, String type);
    
    /**
     * Update interview details
     * @param interviewDTO Interview data with updates
     * @return Updated InterviewDTO, null if update failed
     */
    InterviewDTO updateInterview(InterviewDTO interviewDTO);
    
    /**
     * Get interview by ID
     * @param interviewId Interview ID
     * @return InterviewDTO if found, null otherwise
     */
    InterviewDTO getInterviewById(Long interviewId);
    
    /**
     * Get all interviews for a candidate
     * @param candidateId Candidate ID
     * @return List of interviews for the candidate
     */
    List<InterviewDTO> getInterviewsForCandidate(Long candidateId);
    
    /**
     * Get all interviews for a job
     * @param jobId Job ID
     * @return List of interviews for the job
     */
    List<InterviewDTO> getInterviewsForJob(Long jobId);
    
    /**
     * Update interview status
     * @param interviewId Interview ID
     * @param status New status (SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED)
     * @return true if update successful, false otherwise
     */
    boolean updateInterviewStatus(Long interviewId, String status);
    
    /**
     * Add notes to interview
     * @param interviewId Interview ID
     * @param notes Interview notes
     * @return true if update successful, false otherwise
     */
    boolean addInterviewNotes(Long interviewId, String notes);
    
    /**
     * Cancel interview
     * @param interviewId Interview ID
     * @return true if cancellation successful, false otherwise
     */
    boolean cancelInterview(Long interviewId);
    
    /**
     * Get upcoming interviews (next 7 days)
     * @return List of upcoming interviews
     */
    List<InterviewDTO> getUpcomingInterviews();
    
    /**
     * Get interviews by status
     * @param status Interview status
     * @return List of interviews with the specified status
     */
    List<InterviewDTO> getInterviewsByStatus(String status);
}