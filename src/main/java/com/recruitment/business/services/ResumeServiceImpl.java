package com.recruitment.business.services;

import com.recruitment.business.interfaces.ResumeService;
import com.recruitment.constants.ApplicationConstants;
import com.recruitment.dal.dao.ResumeDAO;
import com.recruitment.dal.dao.CandidateDAO;
import com.recruitment.dto.ResumeDTO;
import com.recruitment.entities.Resume;
import com.recruitment.entities.Candidate;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Resume Service Implementation
 * Handles resume business logic and validation
 */
public class ResumeServiceImpl implements ResumeService {
    private static final Logger logger = LoggerUtil.getLogger(ResumeServiceImpl.class);
    
    private final ResumeDAO resumeDAO;
    private final CandidateDAO candidateDAO;

    public ResumeServiceImpl(ResumeDAO resumeDAO, CandidateDAO candidateDAO) {
        this.resumeDAO = resumeDAO;
        this.candidateDAO = candidateDAO;
    }

    @Override
    public boolean saveResume(Long candidateId, String fileName, String filePath, String extractedText) {
        if (!validateResumeData(candidateId, fileName, filePath, extractedText)) {
            return false;
        }

        try {
            // Verify candidate exists
            Optional<Candidate> candidate = candidateDAO.findById(candidateId);
            if (candidate.isEmpty()) {
                logger.warn("Cannot save resume: Candidate not found - {}", candidateId);
                return false;
            }

            // Check if resume already exists for this candidate
            if (resumeDAO.existsByCandidateId(candidateId)) {
                logger.info("Resume already exists for candidate: {}, updating existing record", candidateId);
                
                // Get existing resume and update it
                Optional<Resume> existingResume = resumeDAO.findByCandidateId(candidateId);
                if (existingResume.isPresent()) {
                    Resume resume = existingResume.get();
                    resume.setFileName(fileName);
                    resume.setFilePath(filePath);
                    resume.setExtractedText(extractedText);
                    resume.setUpdatedAt(LocalDateTime.now());
                    
                    // Extract and update skills
                    List<String> skills = extractSkillsFromText(extractedText);
                    resume.setExtractedSkills(String.join(", ", skills));
                    
                    return resumeDAO.update(resume);
                }
            }

            // Create new resume
            Resume resume = new Resume();
            resume.setCandidateId(candidateId);
            resume.setFileName(fileName);
            resume.setFilePath(filePath);
            resume.setExtractedText(extractedText);
            resume.setUploadedAt(LocalDateTime.now());
            resume.setUpdatedAt(LocalDateTime.now());
            resume.setActive(true);
            
            // Extract skills from text
            List<String> skills = extractSkillsFromText(extractedText);
            resume.setExtractedSkills(String.join(", ", skills));

            Long resumeId = resumeDAO.create(resume);
            
            if (resumeId != null) {
                logger.info("Resume saved successfully for candidate: {} with ID: {}", candidateId, resumeId);
                return true;
            } else {
                logger.error("Failed to save resume for candidate: {}", candidateId);
                return false;
            }

        } catch (Exception e) {
            logger.error("Error saving resume for candidate: {}", candidateId, e);
            return false;
        }
    }

    @Override
    public ResumeDTO getResumeById(Long resumeId) {
        if (resumeId == null) {
            logger.warn("Cannot get resume: ID is null");
            return null;
        }

        try {
            Optional<Resume> resume = resumeDAO.findById(resumeId);
            
            if (resume.isPresent()) {
                return convertToDTOWithCandidateName(resume.get());
            } else {
                logger.info("Resume not found with ID: {}", resumeId);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error getting resume by ID: {}", resumeId, e);
            return null;
        }
    }

    @Override
    public ResumeDTO getResumeByCandidate(Long candidateId) {
        if (candidateId == null) {
            logger.warn("Cannot get resume: Candidate ID is null");
            return null;
        }

        try {
            Optional<Resume> resume = resumeDAO.findByCandidateId(candidateId);
            
            if (resume.isPresent()) {
                return convertToDTOWithCandidateName(resume.get());
            } else {
                logger.info("Resume not found for candidate: {}", candidateId);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error getting resume by candidate ID: {}", candidateId, e);
            return null;
        }
    }

    @Override
    public ResumeDTO updateResume(ResumeDTO resumeDTO) {
        if (resumeDTO.getId() == null) {
            logger.warn("Cannot update resume: ID is null");
            return null;
        }

        try {
            Optional<Resume> existingResume = resumeDAO.findById(resumeDTO.getId());
            if (existingResume.isEmpty()) {
                logger.warn("Resume not found for update with ID: {}", resumeDTO.getId());
                return null;
            }

            Resume resume = convertToEntity(resumeDTO);
            resume.setUploadedAt(existingResume.get().getUploadedAt()); // Preserve upload date
            
            boolean success = resumeDAO.update(resume);
            
            if (success) {
                logger.info("Resume updated successfully: {}", resumeDTO.getId());
                return resumeDTO;
            } else {
                logger.error("Failed to update resume: {}", resumeDTO.getId());
                return null;
            }

        } catch (Exception e) {
            logger.error("Error updating resume: {}", resumeDTO.getId(), e);
            return null;
        }
    }

    @Override
    public boolean deleteResume(Long resumeId) {
        if (resumeId == null) {
            logger.warn("Cannot delete resume: ID is null");
            return false;
        }

        try {
            boolean success = resumeDAO.delete(resumeId);
            
            if (success) {
                logger.info("Resume deleted successfully with ID: {}", resumeId);
            } else {
                logger.warn("Failed to delete resume with ID: {}", resumeId);
            }
            
            return success;

        } catch (Exception e) {
            logger.error("Error deleting resume with ID: {}", resumeId, e);
            return false;
        }
    }

    @Override
    public List<ResumeDTO> searchResumesByContent(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllResumes();
        }

        try {
            List<Resume> resumes = resumeDAO.searchByContent(searchTerm.trim());
            return resumes.stream()
                    .map(this::convertToDTOWithCandidateName)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error searching resumes by content: {}", searchTerm, e);
            return List.of();
        }
    }

    @Override
    public List<ResumeDTO> getAllResumes() {
        try {
            List<Resume> resumes = resumeDAO.findAllActive();
            return resumes.stream()
                    .map(this::convertToDTOWithCandidateName)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting all resumes", e);
            return List.of();
        }
    }

    @Override
    public List<String> extractAndUpdateSkills(Long resumeId) {
        if (resumeId == null) {
            logger.warn("Cannot extract skills: Resume ID is null");
            return List.of();
        }

        try {
            Optional<Resume> resume = resumeDAO.findById(resumeId);
            if (resume.isEmpty()) {
                logger.warn("Resume not found for skill extraction: {}", resumeId);
                return List.of();
            }

            String extractedText = resume.get().getExtractedText();
            List<String> skills = extractSkillsFromText(extractedText);
            
            // Update resume with extracted skills
            String skillsString = String.join(", ", skills);
            boolean success = resumeDAO.updateExtractedSkills(resumeId, skillsString);
            
            if (success) {
                logger.info("Skills extracted and updated for resume: {}", resumeId);
            }
            
            return skills;

        } catch (Exception e) {
            logger.error("Error extracting and updating skills for resume: {}", resumeId, e);
            return List.of();
        }
    }

    @Override
    public boolean isValidResumeFormat(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return false;
        }

        String lowerFileName = fileName.toLowerCase();
        return Arrays.stream(ApplicationConstants.SUPPORTED_RESUME_FORMATS)
                .anyMatch(format -> lowerFileName.endsWith(format));
    }

    @Override
    public String getResumeFilePath(Long resumeId) {
        if (resumeId == null) {
            return null;
        }

        try {
            Optional<Resume> resume = resumeDAO.findById(resumeId);
            return resume.map(Resume::getFilePath).orElse(null);

        } catch (Exception e) {
            logger.error("Error getting resume file path: {}", resumeId, e);
            return null;
        }
    }

    /**
     * Validate resume data
     */
    private boolean validateResumeData(Long candidateId, String fileName, String filePath, String extractedText) {
        if (candidateId == null) {
            logger.warn("Validation failed: Candidate ID is required");
            return false;
        }

        if (fileName == null || fileName.trim().isEmpty()) {
            logger.warn("Validation failed: File name is required");
            return false;
        }

        if (filePath == null || filePath.trim().isEmpty()) {
            logger.warn("Validation failed: File path is required");
            return false;
        }

        if (!isValidResumeFormat(fileName)) {
            logger.warn("Validation failed: Unsupported file format - {}", fileName);
            return false;
        }

        if (extractedText == null || extractedText.trim().isEmpty()) {
            logger.warn("Validation failed: Extracted text is empty");
            return false;
        }

        return true;
    }

    /**
     * Extract skills from resume text
     */
    private List<String> extractSkillsFromText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return List.of();
        }

        // Common technical skills to look for
        String[] commonSkills = {
            "java", "python", "javascript", "c++", "c#", "sql", "mysql", "postgresql",
            "spring", "hibernate", "react", "angular", "vue", "node.js", "express",
            "docker", "kubernetes", "aws", "azure", "gcp", "jenkins", "git", "maven",
            "gradle", "junit", "selenium", "rest", "soap", "microservices", "agile",
            "scrum", "html", "css", "bootstrap", "jquery", "mongodb", "redis",
            "elasticsearch", "kafka", "rabbitmq", "linux", "windows", "macos",
            "tensorflow", "pytorch", "machine learning", "data science", "analytics"
        };

        String textLower = text.toLowerCase();
        return Arrays.stream(commonSkills)
                .filter(skill -> textLower.contains(skill))
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Convert Resume entity to ResumeDTO with candidate name
     */
    private ResumeDTO convertToDTOWithCandidateName(Resume resume) {
        String candidateName = "";

        try {
            Optional<Candidate> candidate = candidateDAO.findById(resume.getCandidateId());
            if (candidate.isPresent()) {
                candidateName = candidate.get().getFullName();
            }
        } catch (Exception e) {
            logger.warn("Error fetching candidate name for resume DTO: {}", resume.getId(), e);
        }

        return new ResumeDTO(
            resume.getId(),
            resume.getCandidateId(),
            candidateName,
            resume.getFileName(),
            resume.getFilePath(),
            resume.getExtractedText(),
            resume.getExtractedSkills(),
            resume.getUploadedAt(),
            resume.getUpdatedAt(),
            resume.isActive()
        );
    }

    /**
     * Convert ResumeDTO to Resume entity
     */
    private Resume convertToEntity(ResumeDTO dto) {
        Resume resume = new Resume();
        resume.setId(dto.getId());
        resume.setCandidateId(dto.getCandidateId());
        resume.setFileName(dto.getFileName());
        resume.setFilePath(dto.getFilePath());
        resume.setExtractedText(dto.getExtractedText());
        resume.setExtractedSkills(dto.getExtractedSkills());
        resume.setUploadedAt(dto.getUploadedAt());
        resume.setUpdatedAt(LocalDateTime.now());
        resume.setActive(dto.isActive());
        return resume;
    }
}