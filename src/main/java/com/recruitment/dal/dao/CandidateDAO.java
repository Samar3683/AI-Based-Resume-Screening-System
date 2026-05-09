package com.recruitment.dal.dao;

import com.recruitment.entities.Candidate;
import java.util.List;
import java.util.Optional;

/**
 * Candidate Data Access Object interface
 * Maintains single responsibility for candidate data operations
 */
public interface CandidateDAO {
    
    /**
     * Create a new candidate
     * @param candidate Candidate entity to create
     * @return Generated candidate ID
     */
    Long create(Candidate candidate);
    
    /**
     * Find candidate by ID
     * @param id Candidate ID
     * @return Optional Candidate entity
     */
    Optional<Candidate> findById(Long id);
    
    /**
     * Find candidate by email
     * @param email Email to search
     * @return Optional Candidate entity
     */
    Optional<Candidate> findByEmail(String email);
    
    /**
     * Update existing candidate
     * @param candidate Candidate entity with updated data
     * @return true if update successful
     */
    boolean update(Candidate candidate);
    
    /**
     * Delete candidate by ID
     * @param id Candidate ID to delete
     * @return true if deletion successful
     */
    boolean delete(Long id);
    
    /**
     * Get all active candidates
     * @return List of active candidates
     */
    List<Candidate> findAllActive();
    
    /**
     * Search candidates by term
     * @param searchTerm Search term to match
     * @return List of matching candidates
     */
    List<Candidate> searchCandidates(String searchTerm);
    
    /**
     * Find candidates by experience range
     * @param minExperience Minimum years of experience
     * @param maxExperience Maximum years of experience
     * @return List of candidates within experience range
     */
    List<Candidate> findByExperienceRange(int minExperience, int maxExperience);
    
    /**
     * Check if email exists
     * @param email Email to check
     * @return true if email exists
     */
    boolean existsByEmail(String email);
    
    /**
     * Get candidates count
     * @return Total number of active candidates
     */
    long getActiveCount();
}