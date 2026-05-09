package com.recruitment.dal.dao;

import com.recruitment.entities.Resume;
import java.util.List;
import java.util.Optional;

/**
 * Resume Data Access Object interface
 * Defines database operations for resumes
 */
public interface ResumeDAO {
    
    /**
     * Create a new resume record
     * @param resume Resume entity to create
     * @return Generated ID if successful, null otherwise
     */
    Long create(Resume resume);
    
    /**
     * Find resume by ID
     * @param id Resume ID
     * @return Optional containing Resume if found
     */
    Optional<Resume> findById(Long id);
    
    /**
     * Find resume by candidate ID
     * @param candidateId Candidate ID
     * @return Optional containing Resume if found
     */
    Optional<Resume> findByCandidateId(Long candidateId);
    
    /**
     * Update existing resume
     * @param resume Resume entity with updated data
     * @return true if update successful, false otherwise
     */
    boolean update(Resume resume);
    
    /**
     * Delete resume (soft delete)
     * @param id Resume ID to delete
     * @return true if deletion successful, false otherwise
     */
    boolean delete(Long id);
    
    /**
     * Find all active resumes
     * @return List of active resumes
     */
    List<Resume> findAllActive();
    
    /**
     * Search resumes by extracted text content
     * @param searchTerm Search term to match
     * @return List of matching resumes
     */
    List<Resume> searchByContent(String searchTerm);
    
    /**
     * Update extracted skills for a resume
     * @param resumeId Resume ID
     * @param extractedSkills Comma-separated skills
     * @return true if update successful, false otherwise
     */
    boolean updateExtractedSkills(Long resumeId, String extractedSkills);
    
    /**
     * Check if resume exists for candidate
     * @param candidateId Candidate ID
     * @return true if resume exists, false otherwise
     */
    boolean existsByCandidateId(Long candidateId);
}