package com.recruitment.business.services;

import com.recruitment.business.interfaces.CandidateService;
import com.recruitment.dal.dao.CandidateDAO;
import com.recruitment.dto.CandidateDTO;
import com.recruitment.entities.Candidate;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Candidate Service Implementation
 * Handles candidate business logic and validation
 */
public class CandidateServiceImpl implements CandidateService {
    private static final Logger logger = LoggerUtil.getLogger(CandidateServiceImpl.class);
    
    private final CandidateDAO candidateDAO;

    public CandidateServiceImpl(CandidateDAO candidateDAO) {
        this.candidateDAO = candidateDAO;
    }

    @Override
    public CandidateDTO createCandidate(CandidateDTO candidateDTO) {
        if (!validateCandidateData(candidateDTO)) {
            logger.warn("Invalid candidate data provided");
            return null;
        }

        try {
            // Check if email already exists
            if (candidateDAO.existsByEmail(candidateDTO.getEmail())) {
                logger.warn("Candidate creation failed: Email already exists - {}", candidateDTO.getEmail());
                return null;
            }

            Candidate candidate = convertToEntity(candidateDTO);
            Long candidateId = candidateDAO.create(candidate);
            
            if (candidateId != null) {
                candidate.setId(candidateId);
                logger.info("Candidate created successfully: {} with ID: {}", 
                           candidateDTO.getEmail(), candidateId);
                return convertToDTO(candidate);
            } else {
                logger.error("Failed to create candidate: {}", candidateDTO.getEmail());
                return null;
            }

        } catch (Exception e) {
            logger.error("Error creating candidate: {}", candidateDTO.getEmail(), e);
            return null;
        }
    }

    @Override
    public CandidateDTO updateCandidate(CandidateDTO candidateDTO) {
        if (candidateDTO.getId() == null) {
            logger.warn("Cannot update candidate: ID is null");
            return null;
        }

        if (!validateCandidateData(candidateDTO)) {
            logger.warn("Invalid candidate data provided for update");
            return null;
        }

        try {
            // Check if candidate exists
            Optional<Candidate> existingCandidate = candidateDAO.findById(candidateDTO.getId());
            if (existingCandidate.isEmpty()) {
                logger.warn("Candidate not found for update with ID: {}", candidateDTO.getId());
                return null;
            }

            // Check if email is being changed and if new email already exists
            Candidate existing = existingCandidate.get();
            if (!existing.getEmail().equals(candidateDTO.getEmail()) && 
                candidateDAO.existsByEmail(candidateDTO.getEmail())) {
                logger.warn("Update failed: Email already exists - {}", candidateDTO.getEmail());
                return null;
            }

            Candidate candidate = convertToEntity(candidateDTO);
            candidate.setCreatedAt(existing.getCreatedAt()); // Preserve creation date
            
            boolean success = candidateDAO.update(candidate);
            
            if (success) {
                logger.info("Candidate updated successfully: {}", candidateDTO.getEmail());
                return convertToDTO(candidate);
            } else {
                logger.error("Failed to update candidate: {}", candidateDTO.getEmail());
                return null;
            }

        } catch (Exception e) {
            logger.error("Error updating candidate: {}", candidateDTO.getEmail(), e);
            return null;
        }
    }

    @Override
    public CandidateDTO getCandidateById(Long candidateId) {
        if (candidateId == null) {
            logger.warn("Cannot get candidate: ID is null");
            return null;
        }

        try {
            Optional<Candidate> candidate = candidateDAO.findById(candidateId);
            
            if (candidate.isPresent()) {
                return convertToDTO(candidate.get());
            } else {
                logger.info("Candidate not found with ID: {}", candidateId);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error getting candidate by ID: {}", candidateId, e);
            return null;
        }
    }

    @Override
    public CandidateDTO getCandidateByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            logger.warn("Cannot get candidate: Email is null or empty");
            return null;
        }

        try {
            Optional<Candidate> candidate = candidateDAO.findByEmail(email.trim());
            
            if (candidate.isPresent()) {
                return convertToDTO(candidate.get());
            } else {
                logger.info("Candidate not found with email: {}", email);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error getting candidate by email: {}", email, e);
            return null;
        }
    }

    @Override
    public List<CandidateDTO> getAllCandidates() {
        try {
            List<Candidate> candidates = candidateDAO.findAllActive();
            return candidates.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting all candidates", e);
            return List.of();
        }
    }

    @Override
    public List<CandidateDTO> searchCandidates(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllCandidates();
        }

        try {
            List<Candidate> candidates = candidateDAO.searchCandidates(searchTerm.trim());
            return candidates.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error searching candidates with term: {}", searchTerm, e);
            return List.of();
        }
    }

    @Override
    public boolean deleteCandidate(Long candidateId) {
        if (candidateId == null) {
            logger.warn("Cannot delete candidate: ID is null");
            return false;
        }

        try {
            boolean success = candidateDAO.delete(candidateId);
            
            if (success) {
                logger.info("Candidate deleted successfully with ID: {}", candidateId);
            } else {
                logger.warn("Failed to delete candidate with ID: {}", candidateId);
            }
            
            return success;

        } catch (Exception e) {
            logger.error("Error deleting candidate with ID: {}", candidateId, e);
            return false;
        }
    }

    @Override
    public boolean isEmailAvailable(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        try {
            return !candidateDAO.existsByEmail(email.trim());
        } catch (Exception e) {
            logger.error("Error checking email availability: {}", email, e);
            return false;
        }
    }

    @Override
    public List<CandidateDTO> getCandidatesBySkill(String skill) {
        if (skill == null || skill.trim().isEmpty()) {
            return List.of();
        }

        try {
            // Use search functionality to find candidates with specific skill
            return searchCandidates(skill);

        } catch (Exception e) {
            logger.error("Error getting candidates by skill: {}", skill, e);
            return List.of();
        }
    }

    @Override
    public List<CandidateDTO> getCandidatesByExperience(int minYears, int maxYears) {
        try {
            List<Candidate> allCandidates = candidateDAO.findAllActive();
            
            return allCandidates.stream()
                    .filter(candidate -> {
                        Integer experience = candidate.getYearsExperience();
                        return experience != null && experience >= minYears && experience <= maxYears;
                    })
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting candidates by experience range: {}-{}", minYears, maxYears, e);
            return List.of();
        }
    }

    @Override
    public long getActiveCandidatesCount() {
        try {
            return candidateDAO.getActiveCount();
        } catch (Exception e) {
            logger.error("Error getting active candidates count", e);
            return 0;
        }
    }

    /**
     * Validate candidate data
     */
    private boolean validateCandidateData(CandidateDTO candidateDTO) {
        if (candidateDTO == null) {
            return false;
        }

        if (candidateDTO.getFullName() == null || candidateDTO.getFullName().trim().isEmpty()) {
            logger.warn("Validation failed: Full name is required");
            return false;
        }

        if (candidateDTO.getEmail() == null || candidateDTO.getEmail().trim().isEmpty()) {
            logger.warn("Validation failed: Email is required");
            return false;
        }

        if (!isValidEmail(candidateDTO.getEmail())) {
            logger.warn("Validation failed: Invalid email format - {}", candidateDTO.getEmail());
            return false;
        }

        if (candidateDTO.getYearsExperience() != null && candidateDTO.getYearsExperience() < 0) {
            logger.warn("Validation failed: Years of experience cannot be negative");
            return false;
        }

        return true;
    }

    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    /**
     * Convert CandidateDTO to Candidate entity
     */
    private Candidate convertToEntity(CandidateDTO dto) {
        Candidate candidate = new Candidate();
        candidate.setId(dto.getId());
        candidate.setFullName(dto.getFullName());
        candidate.setEmail(dto.getEmail());
        candidate.setPhone(dto.getPhone());
        candidate.setEducation(dto.getEducation());
        candidate.setYearsExperience(dto.getYearsExperience());
        candidate.setCurrentPosition(dto.getCurrentPosition());
        candidate.setSkills(dto.getSkills());
        candidate.setLocation(dto.getLocation());
        candidate.setCreatedAt(dto.getCreatedAt() != null ? dto.getCreatedAt() : LocalDateTime.now());
        candidate.setUpdatedAt(LocalDateTime.now());
        candidate.setActive(true);
        return candidate;
    }

    /**
     * Convert Candidate entity to CandidateDTO
     */
    private CandidateDTO convertToDTO(Candidate candidate) {
        return new CandidateDTO(
            candidate.getId(),
            candidate.getFullName(),
            candidate.getEmail(),
            candidate.getPhone(),
            candidate.getEducation(),
            candidate.getYearsExperience(),
            candidate.getCurrentPosition(),
            candidate.getSkills(),
            candidate.getLocation(),
            candidate.getCreatedAt(),
            candidate.getUpdatedAt(),
            candidate.isActive()
        );
    }
}