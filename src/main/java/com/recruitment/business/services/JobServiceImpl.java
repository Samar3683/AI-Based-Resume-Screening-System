package com.recruitment.business.services;

import com.recruitment.business.interfaces.JobService;
import com.recruitment.dal.dao.JobPostDAO;
import com.recruitment.dto.JobDTO;
import com.recruitment.entities.JobPost;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Job Service Implementation
 * Handles job posting business logic and validation
 */
public class JobServiceImpl implements JobService {
    private static final Logger logger = LoggerUtil.getLogger(JobServiceImpl.class);
    
    private final JobPostDAO jobPostDAO;

    public JobServiceImpl(JobPostDAO jobPostDAO) {
        this.jobPostDAO = jobPostDAO;
    }

    @Override
    public JobDTO createJob(JobDTO jobDTO) {
        if (!validateJobData(jobDTO)) {
            logger.warn("Invalid job data provided");
            return null;
        }

        try {
            // Check if job title already exists
            if (jobPostDAO.existsByTitle(jobDTO.getTitle())) {
                logger.warn("Job creation failed: Title already exists - {}", jobDTO.getTitle());
                return null;
            }

            JobPost jobPost = convertToEntity(jobDTO);
            Long jobId = jobPostDAO.create(jobPost);
            
            if (jobId != null) {
                jobPost.setId(jobId);
                logger.info("Job created successfully: {} with ID: {}", 
                           jobDTO.getTitle(), jobId);
                return convertToDTO(jobPost);
            } else {
                logger.error("Failed to create job: {}", jobDTO.getTitle());
                return null;
            }

        } catch (Exception e) {
            logger.error("Error creating job: {}", jobDTO.getTitle(), e);
            return null;
        }
    }

    @Override
    public JobDTO updateJob(JobDTO jobDTO) {
        if (jobDTO.getId() == null) {
            logger.warn("Cannot update job: ID is null");
            return null;
        }

        if (!validateJobData(jobDTO)) {
            logger.warn("Invalid job data provided for update");
            return null;
        }

        try {
            // Check if job exists
            Optional<JobPost> existingJob = jobPostDAO.findById(jobDTO.getId());
            if (existingJob.isEmpty()) {
                logger.warn("Job not found for update with ID: {}", jobDTO.getId());
                return null;
            }

            // Check if title is being changed and if new title already exists
            JobPost existing = existingJob.get();
            if (!existing.getTitle().equals(jobDTO.getTitle()) && 
                jobPostDAO.existsByTitle(jobDTO.getTitle())) {
                logger.warn("Update failed: Job title already exists - {}", jobDTO.getTitle());
                return null;
            }

            JobPost jobPost = convertToEntity(jobDTO);
            jobPost.setCreatedAt(existing.getCreatedAt()); // Preserve creation date
            jobPost.setPostedBy(existing.getPostedBy()); // Preserve original poster
            
            boolean success = jobPostDAO.update(jobPost);
            
            if (success) {
                logger.info("Job updated successfully: {}", jobDTO.getTitle());
                return convertToDTO(jobPost);
            } else {
                logger.error("Failed to update job: {}", jobDTO.getTitle());
                return null;
            }

        } catch (Exception e) {
            logger.error("Error updating job: {}", jobDTO.getTitle(), e);
            return null;
        }
    }

    @Override
    public JobDTO getJobById(Long jobId) {
        if (jobId == null) {
            logger.warn("Cannot get job: ID is null");
            return null;
        }

        try {
            Optional<JobPost> jobPost = jobPostDAO.findById(jobId);
            
            if (jobPost.isPresent()) {
                return convertToDTO(jobPost.get());
            } else {
                logger.info("Job not found with ID: {}", jobId);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error getting job by ID: {}", jobId, e);
            return null;
        }
    }

    @Override
    public List<JobDTO> getAllActiveJobs() {
        try {
            List<JobPost> jobPosts = jobPostDAO.findAllActive();
            return jobPosts.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting all active jobs", e);
            return List.of();
        }
    }

    @Override
    public List<JobDTO> searchJobs(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllActiveJobs();
        }

        try {
            List<JobPost> jobPosts = jobPostDAO.searchJobs(searchTerm.trim());
            return jobPosts.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error searching jobs with term: {}", searchTerm, e);
            return List.of();
        }
    }

    @Override
    public List<JobDTO> getJobsByDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            return List.of();
        }

        try {
            List<JobPost> jobPosts = jobPostDAO.findByDepartment(department.trim());
            return jobPosts.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting jobs by department: {}", department, e);
            return List.of();
        }
    }

    @Override
    public boolean deleteJob(Long jobId) {
        if (jobId == null) {
            logger.warn("Cannot delete job: ID is null");
            return false;
        }

        try {
            boolean success = jobPostDAO.delete(jobId);
            
            if (success) {
                logger.info("Job deleted successfully with ID: {}", jobId);
            } else {
                logger.warn("Failed to delete job with ID: {}", jobId);
            }
            
            return success;

        } catch (Exception e) {
            logger.error("Error deleting job with ID: {}", jobId, e);
            return false;
        }
    }

    @Override
    public boolean isJobTitleAvailable(String title) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }
        
        try {
            return !jobPostDAO.existsByTitle(title.trim());
        } catch (Exception e) {
            logger.error("Error checking job title availability: {}", title, e);
            return false;
        }
    }

    @Override
    public List<JobDTO> getJobsForExperienceLevel(int experienceYears) {
        try {
            List<JobPost> jobPosts = jobPostDAO.findByMinimumExperience(experienceYears);
            return jobPosts.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting jobs for experience level: {}", experienceYears, e);
            return List.of();
        }
    }

    /**
     * Validate job data
     */
    private boolean validateJobData(JobDTO jobDTO) {
        if (jobDTO == null) {
            return false;
        }

        if (jobDTO.getTitle() == null || jobDTO.getTitle().trim().isEmpty()) {
            logger.warn("Validation failed: Job title is required");
            return false;
        }

        if (jobDTO.getDescription() == null || jobDTO.getDescription().trim().isEmpty()) {
            logger.warn("Validation failed: Job description is required");
            return false;
        }

        if (jobDTO.getDepartment() == null || jobDTO.getDepartment().trim().isEmpty()) {
            logger.warn("Validation failed: Department is required");
            return false;
        }

        if (jobDTO.getMinimumExperience() != null && jobDTO.getMinimumExperience() < 0) {
            logger.warn("Validation failed: Minimum experience cannot be negative");
            return false;
        }

        if (jobDTO.getPostedBy() == null) {
            logger.warn("Validation failed: Posted by user ID is required");
            return false;
        }

        return true;
    }

    /**
     * Convert JobDTO to JobPost entity
     */
    private JobPost convertToEntity(JobDTO dto) {
        JobPost jobPost = new JobPost();
        jobPost.setId(dto.getId());
        jobPost.setTitle(dto.getTitle());
        jobPost.setDescription(dto.getDescription());
        jobPost.setDepartment(dto.getDepartment());
        jobPost.setRequiredSkills(dto.getRequiredSkills());
        jobPost.setMinimumExperience(dto.getMinimumExperience());
        jobPost.setLocation(dto.getLocation());
        jobPost.setEmploymentType(dto.getEmploymentType());
        jobPost.setSalaryRange(dto.getSalaryRange());
        jobPost.setPostedBy(dto.getPostedBy());
        jobPost.setCreatedAt(dto.getCreatedAt() != null ? dto.getCreatedAt() : LocalDateTime.now());
        jobPost.setUpdatedAt(LocalDateTime.now());
        jobPost.setActive(true);
        return jobPost;
    }

    /**
     * Convert JobPost entity to JobDTO
     */
    private JobDTO convertToDTO(JobPost jobPost) {
        return new JobDTO(
            jobPost.getId(),
            jobPost.getTitle(),
            jobPost.getDescription(),
            jobPost.getDepartment(),
            jobPost.getRequiredSkills(),
            jobPost.getMinimumExperience(),
            jobPost.getLocation(),
            jobPost.getEmploymentType(),
            jobPost.getSalaryRange(),
            jobPost.getPostedBy(),
            jobPost.getCreatedAt(),
            jobPost.getUpdatedAt(),
            jobPost.isActive()
        );
    }
}