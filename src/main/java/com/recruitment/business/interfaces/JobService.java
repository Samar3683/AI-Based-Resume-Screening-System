package com.recruitment.business.interfaces;

import com.recruitment.dto.JobDTO;
import java.util.List;

/**
 * Job Service interface
 * Defines business operations for job management
 */
public interface JobService {
    
    /**
     * Create a new job posting
     * @param jobDTO Job data to create
     * @return Created JobDTO with generated ID, null if creation failed
     */
    JobDTO createJob(JobDTO jobDTO);
    
    /**
     * Update existing job posting
     * @param jobDTO Job data with updates
     * @return Updated JobDTO, null if update failed
     */
    JobDTO updateJob(JobDTO jobDTO);
    
    /**
     * Get job posting by ID
     * @param jobId Job ID to retrieve
     * @return JobDTO if found, null otherwise
     */
    JobDTO getJobById(Long jobId);
    
    /**
     * Get all active job postings
     * @return List of active job postings
     */
    List<JobDTO> getAllActiveJobs();
    
    /**
     * Search job postings by keyword
     * @param searchTerm Search term to match against title, description, skills
     * @return List of matching job postings
     */
    List<JobDTO> searchJobs(String searchTerm);
    
    /**
     * Get job postings by department
     * @param department Department name
     * @return List of job postings in the department
     */
    List<JobDTO> getJobsByDepartment(String department);
    
    /**
     * Delete job posting (soft delete)
     * @param jobId Job ID to delete
     * @return true if deletion successful, false otherwise
     */
    boolean deleteJob(Long jobId);
    
    /**
     * Check if job title is available
     * @param title Job title to check
     * @return true if title is available, false if already exists
     */
    boolean isJobTitleAvailable(String title);
    
    /**
     * Get job postings suitable for candidate experience level
     * @param experienceYears Candidate's years of experience
     * @return List of suitable job postings
     */
    List<JobDTO> getJobsForExperienceLevel(int experienceYears);
}