package com.recruitment.dal.dao;

import com.recruitment.entities.JobPost;
import java.util.List;
import java.util.Optional;

/**
 * JobPost Data Access Object interface
 * Defines database operations for job postings
 */
public interface JobPostDAO {
    
    /**
     * Create a new job posting
     * @param jobPost JobPost entity to create
     * @return Generated ID if successful, null otherwise
     */
    Long create(JobPost jobPost);
    
    /**
     * Find job posting by ID
     * @param id Job posting ID
     * @return Optional containing JobPost if found
     */
    Optional<JobPost> findById(Long id);
    
    /**
     * Update existing job posting
     * @param jobPost JobPost entity with updated data
     * @return true if update successful, false otherwise
     */
    boolean update(JobPost jobPost);
    
    /**
     * Soft delete job posting (set active = false)
     * @param id Job posting ID to delete
     * @return true if deletion successful, false otherwise
     */
    boolean delete(Long id);
    
    /**
     * Find all active job postings
     * @return List of active job postings
     */
    List<JobPost> findAllActive();
    
    /**
     * Search job postings by title or description
     * @param searchTerm Search term to match
     * @return List of matching job postings
     */
    List<JobPost> searchJobs(String searchTerm);
    
    /**
     * Find job postings by department
     * @param department Department name
     * @return List of job postings in the department
     */
    List<JobPost> findByDepartment(String department);
    
    /**
     * Find job postings by minimum experience requirement
     * @param minExperience Minimum years of experience
     * @return List of job postings with specified minimum experience
     */
    List<JobPost> findByMinimumExperience(int minExperience);
    
    /**
     * Check if job posting exists by title
     * @param title Job title to check
     * @return true if job posting exists, false otherwise
     */
    boolean existsByTitle(String title);
}