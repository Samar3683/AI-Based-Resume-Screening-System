package com.recruitment.business.interfaces;

import com.recruitment.dto.ResumeDTO;
import java.util.List;

/**
 * Resume Service interface
 * Defines business operations for resume management
 */
public interface ResumeService {
    
    /**
     * Save resume information to database
     * @param candidateId Candidate ID
     * @param fileName Original file name
     * @param filePath Path to stored file
     * @param extractedText Extracted text content
     * @return true if save successful, false otherwise
     */
    boolean saveResume(Long candidateId, String fileName, String filePath, String extractedText);
    
    /**
     * Get resume by ID
     * @param resumeId Resume ID
     * @return ResumeDTO if found, null otherwise
     */
    ResumeDTO getResumeById(Long resumeId);
    
    /**
     * Get resume by candidate ID
     * @param candidateId Candidate ID
     * @return ResumeDTO if found, null otherwise
     */
    ResumeDTO getResumeByCandidate(Long candidateId);
    
    /**
     * Update resume information
     * @param resumeDTO Resume data with updates
     * @return Updated ResumeDTO, null if update failed
     */
    ResumeDTO updateResume(ResumeDTO resumeDTO);
    
    /**
     * Delete resume (soft delete)
     * @param resumeId Resume ID to delete
     * @return true if deletion successful, false otherwise
     */
    boolean deleteResume(Long resumeId);
    
    /**
     * Search resumes by text content
     * @param searchTerm Search term to match in extracted text
     * @return List of matching resumes
     */
    List<ResumeDTO> searchResumesByContent(String searchTerm);
    
    /**
     * Get all resumes
     * @return List of all active resumes
     */
    List<ResumeDTO> getAllResumes();
    
    /**
     * Extract and update skills from resume text
     * @param resumeId Resume ID
     * @return List of extracted skills
     */
    List<String> extractAndUpdateSkills(Long resumeId);
    
    /**
     * Validate resume file format
     * @param fileName File name to validate
     * @return true if format is supported, false otherwise
     */
    boolean isValidResumeFormat(String fileName);
    
    /**
     * Get resume file path
     * @param resumeId Resume ID
     * @return File path if found, null otherwise
     */
    String getResumeFilePath(Long resumeId);
}