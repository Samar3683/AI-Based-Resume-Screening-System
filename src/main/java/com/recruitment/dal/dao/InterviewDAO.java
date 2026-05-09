package com.recruitment.dal.dao;

import com.recruitment.entities.Interview;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Interview Data Access Object interface
 * Defines database operations for interviews
 */
public interface InterviewDAO {
    
    /**
     * Create a new interview
     * @param interview Interview entity to create
     * @return Generated ID if successful, null otherwise
     */
    Long create(Interview interview);
    
    /**
     * Find interview by ID
     * @param id Interview ID
     * @return Optional containing Interview if found
     */
    Optional<Interview> findById(Long id);
    
    /**
     * Update existing interview
     * @param interview Interview entity with updated data
     * @return true if update successful, false otherwise
     */
    boolean update(Interview interview);
    
    /**
     * Delete interview (soft delete)
     * @param id Interview ID to delete
     * @return true if deletion successful, false otherwise
     */
    boolean delete(Long id);
    
    /**
     * Find all interviews for a candidate
     * @param candidateId Candidate ID
     * @return List of interviews for the candidate
     */
    List<Interview> findByCandidateId(Long candidateId);
    
    /**
     * Find all interviews for a job
     * @param jobId Job ID
     * @return List of interviews for the job
     */
    List<Interview> findByJobId(Long jobId);
    
    /**
     * Find interviews by status
     * @param status Interview status
     * @return List of interviews with the specified status
     */
    List<Interview> findByStatus(String status);
    
    /**
     * Find interviews scheduled between dates
     * @param startDate Start date
     * @param endDate End date
     * @return List of interviews in the date range
     */
    List<Interview> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Update interview status
     * @param interviewId Interview ID
     * @param status New status
     * @return true if update successful, false otherwise
     */
    boolean updateStatus(Long interviewId, String status);
    
    /**
     * Update interview notes
     * @param interviewId Interview ID
     * @param notes Interview notes
     * @return true if update successful, false otherwise
     */
    boolean updateNotes(Long interviewId, String notes);
}