package com.recruitment.dal.implementations;

import com.recruitment.dal.dao.JobPostDAO;
import com.recruitment.dal.connection.DatabaseConnectionManager;
import com.recruitment.entities.JobPost;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JobPost DAO Implementation
 * Handles all job posting related database operations
 */
public class JobPostDAOImpl implements JobPostDAO {
    private static final Logger logger = LoggerUtil.getLogger(JobPostDAOImpl.class);
    private final DatabaseConnectionManager connectionManager;

    // SQL Queries
    private static final String INSERT_JOB = 
        "INSERT INTO job_posts (title, description, department, required_skills, " +
        "minimum_experience, location, employment_type, salary_range, posted_by, " +
        "created_at, updated_at, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_ID = 
        "SELECT id, title, description, department, required_skills, minimum_experience, " +
        "location, employment_type, salary_range, posted_by, created_at, updated_at, active " +
        "FROM job_posts WHERE id = ?";
    
    private static final String UPDATE_JOB = 
        "UPDATE job_posts SET title = ?, description = ?, department = ?, " +
        "required_skills = ?, minimum_experience = ?, location = ?, employment_type = ?, " +
        "salary_range = ?, updated_at = ?, active = ? WHERE id = ?";
    
    private static final String DELETE_JOB = 
        "UPDATE job_posts SET active = false, updated_at = ? WHERE id = ?";
    
    private static final String SELECT_ALL_ACTIVE = 
        "SELECT id, title, description, department, required_skills, minimum_experience, " +
        "location, employment_type, salary_range, posted_by, created_at, updated_at, active " +
        "FROM job_posts WHERE active = true ORDER BY created_at DESC";
    
    private static final String SEARCH_JOBS = 
        "SELECT id, title, description, department, required_skills, minimum_experience, " +
        "location, employment_type, salary_range, posted_by, created_at, updated_at, active " +
        "FROM job_posts WHERE active = true AND (title LIKE ? OR description LIKE ? OR " +
        "required_skills LIKE ? OR department LIKE ?) ORDER BY created_at DESC";
    
    private static final String SELECT_BY_DEPARTMENT = 
        "SELECT id, title, description, department, required_skills, minimum_experience, " +
        "location, employment_type, salary_range, posted_by, created_at, updated_at, active " +
        "FROM job_posts WHERE active = true AND department = ? ORDER BY created_at DESC";
    
    private static final String SELECT_BY_MIN_EXPERIENCE = 
        "SELECT id, title, description, department, required_skills, minimum_experience, " +
        "location, employment_type, salary_range, posted_by, created_at, updated_at, active " +
        "FROM job_posts WHERE active = true AND minimum_experience <= ? ORDER BY created_at DESC";
    
    private static final String EXISTS_BY_TITLE = 
        "SELECT COUNT(*) FROM job_posts WHERE title = ? AND active = true";

    public JobPostDAOImpl() {
        this.connectionManager = DatabaseConnectionManager.getInstance();
    }

    @Override
    public Long create(JobPost jobPost) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(INSERT_JOB, Statement.RETURN_GENERATED_KEYS);
            
            LocalDateTime now = LocalDateTime.now();
            
            statement.setString(1, jobPost.getTitle());
            statement.setString(2, jobPost.getDescription());
            statement.setString(3, jobPost.getDepartment());
            statement.setString(4, jobPost.getRequiredSkills());
            statement.setObject(5, jobPost.getMinimumExperience());
            statement.setString(6, jobPost.getLocation());
            statement.setString(7, jobPost.getEmploymentType());
            statement.setString(8, jobPost.getSalaryRange());
            statement.setLong(9, jobPost.getPostedBy());
            statement.setTimestamp(10, Timestamp.valueOf(now));
            statement.setTimestamp(11, Timestamp.valueOf(now));
            statement.setBoolean(12, jobPost.isActive());
            
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows > 0) {
                resultSet = statement.getGeneratedKeys();
                if (resultSet.next()) {
                    Long generatedId = resultSet.getLong(1);
                    logger.info("Job post created successfully with ID: {}", generatedId);
                    return generatedId;
                }
            }
            
            return null;
            
        } catch (SQLException e) {
            logger.error("Error creating job post: {}", jobPost.getTitle(), e);
            return null;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<JobPost> findById(Long id) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_ID);
            statement.setLong(1, id);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                JobPost jobPost = mapResultSetToJobPost(resultSet);
                return Optional.of(jobPost);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding job post by ID: {}", id, e);
            return Optional.empty();
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean update(JobPost jobPost) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(UPDATE_JOB);
            
            statement.setString(1, jobPost.getTitle());
            statement.setString(2, jobPost.getDescription());
            statement.setString(3, jobPost.getDepartment());
            statement.setString(4, jobPost.getRequiredSkills());
            statement.setObject(5, jobPost.getMinimumExperience());
            statement.setString(6, jobPost.getLocation());
            statement.setString(7, jobPost.getEmploymentType());
            statement.setString(8, jobPost.getSalaryRange());
            statement.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            statement.setBoolean(10, jobPost.isActive());
            statement.setLong(11, jobPost.getId());
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Job post updated successfully: {}", jobPost.getTitle());
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating job post: {}", jobPost.getTitle(), e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    @Override
    public boolean delete(Long id) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(DELETE_JOB);
            statement.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(2, id);
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Job post soft deleted successfully with ID: {}", id);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error deleting job post with ID: {}", id, e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    @Override
    public List<JobPost> findAllActive() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<JobPost> jobPosts = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_ALL_ACTIVE);
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                JobPost jobPost = mapResultSetToJobPost(resultSet);
                jobPosts.add(jobPost);
            }
            
            return jobPosts;
            
        } catch (SQLException e) {
            logger.error("Error finding all active job posts", e);
            return jobPosts;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<JobPost> searchJobs(String searchTerm) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<JobPost> jobPosts = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SEARCH_JOBS);
            
            String searchPattern = "%" + searchTerm + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);
            statement.setString(4, searchPattern);
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                JobPost jobPost = mapResultSetToJobPost(resultSet);
                jobPosts.add(jobPost);
            }
            
            return jobPosts;
            
        } catch (SQLException e) {
            logger.error("Error searching job posts with term: {}", searchTerm, e);
            return jobPosts;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<JobPost> findByDepartment(String department) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<JobPost> jobPosts = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_DEPARTMENT);
            statement.setString(1, department);
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                JobPost jobPost = mapResultSetToJobPost(resultSet);
                jobPosts.add(jobPost);
            }
            
            return jobPosts;
            
        } catch (SQLException e) {
            logger.error("Error finding job posts by department: {}", department, e);
            return jobPosts;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<JobPost> findByMinimumExperience(int minExperience) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<JobPost> jobPosts = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_MIN_EXPERIENCE);
            statement.setInt(1, minExperience);
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                JobPost jobPost = mapResultSetToJobPost(resultSet);
                jobPosts.add(jobPost);
            }
            
            return jobPosts;
            
        } catch (SQLException e) {
            logger.error("Error finding job posts by minimum experience: {}", minExperience, e);
            return jobPosts;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean existsByTitle(String title) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(EXISTS_BY_TITLE);
            statement.setString(1, title);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            
            return false;
            
        } catch (SQLException e) {
            logger.error("Error checking job title existence: {}", title, e);
            return false;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    /**
     * Map ResultSet to JobPost entity
     */
    private JobPost mapResultSetToJobPost(ResultSet resultSet) throws SQLException {
        JobPost jobPost = new JobPost();
        jobPost.setId(resultSet.getLong("id"));
        jobPost.setTitle(resultSet.getString("title"));
        jobPost.setDescription(resultSet.getString("description"));
        jobPost.setDepartment(resultSet.getString("department"));
        jobPost.setRequiredSkills(resultSet.getString("required_skills"));
        
        Object minExp = resultSet.getObject("minimum_experience");
        if (minExp != null) {
            jobPost.setMinimumExperience((Integer) minExp);
        }
        
        jobPost.setLocation(resultSet.getString("location"));
        jobPost.setEmploymentType(resultSet.getString("employment_type"));
        jobPost.setSalaryRange(resultSet.getString("salary_range"));
        jobPost.setPostedBy(resultSet.getLong("posted_by"));
        
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            jobPost.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            jobPost.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        jobPost.setActive(resultSet.getBoolean("active"));
        return jobPost;
    }

    /**
     * Close database resources safely
     */
    private void closeResources(ResultSet resultSet, PreparedStatement statement, Connection connection) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                logger.warn("Error closing ResultSet", e);
            }
        }
        
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                logger.warn("Error closing PreparedStatement", e);
            }
        }
        
        if (connection != null) {
            connectionManager.returnConnection(connection);
        }
    }
}