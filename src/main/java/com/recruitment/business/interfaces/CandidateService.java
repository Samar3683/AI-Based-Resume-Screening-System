package com.recruitment.business.interfaces;

import com.recruitment.dto.CandidateDTO;
import java.util.List;

/**
 * Candidate Service interface
 * Defines business operations for candidate management
 */
public interface CandidateService {
    
    /**
     * Create new candidate
     * @param candidateDTO Candidate data
     * @return Created candidate DTO with generated ID
     */
    CandidateDTO createCandidate(CandidateDTO candidateDTO);
    
    /**
     * Update existing candidate
     * @param candidateDTO Updated candidate data
     * @return Updated candidate DTO
     */
    CandidateDTO updateCandidate(CandidateDTO candidateDTO);
    
    /**
     * Get candidate by ID
     * @param candidateId Candidate ID
     * @return Candidate DTO if found, null otherwise
     */
    CandidateDTO getCandidateById(Long candidateId);
    
    /**
     * Get candidate by email
     * @param email Candidate email
     * @return Candidate DTO if found, null otherwise
     */
    CandidateDTO getCandidateByEmail(String email);
    
    /**
     * Get all active candidates
     * @return List of active candidates
     */
    List<CandidateDTO> getAllCandidates();
    
    /**
     * Search candidates by term
     * @param searchTerm Search term to match
     * @return List of matching candidates
     */
    List<CandidateDTO> searchCandidates(String searchTerm);
    
    /**
     * Find candidates by experience range
     * @param minExperience Minimum years of experience
     * @param maxExperience Maximum years of experience
     * @return List of candidates within experience range
     */
    List<CandidateDTO> getCandidatesByExperience(int minExperience, int maxExperience);
    
    /**
     * Find candidates by skill
     * @param skill Skill to search for
     * @return List of candidates with the skill
     */
    List<CandidateDTO> getCandidatesBySkill(String skill);
    
    /**
     * Delete candidate (soft delete)
     * @param candidateId Candidate ID to delete
     * @return true if deletion successful
     */
    boolean deleteCandidate(Long candidateId);
    
    /**
     * Check if email is available
     * @param email Email to check
     * @return true if email is available
     */
    boolean isEmailAvailable(String email);
    
    /**
     * Get total count of active candidates
     * @return Number of active candidates
     */
    long getActiveCandidatesCount();
}