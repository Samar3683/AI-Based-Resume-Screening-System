package com.recruitment.dal.implementations;

import com.recruitment.dal.dao.ResumeDAO;
import com.recruitment.dal.connection.DatabaseConnectionManager;
import com.recruitment.entities.Resume;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Resume DAO Implementation
 * Handles all resume-related database operations
 */
public class ResumeDAOImpl implements ResumeDAO {
    private static final Logger logger = LoggerUtil.getLogger(ResumeDAOImpl.class);
    private final DatabaseConnectionManager connectionManager;

    // SQL Queries
    private static final String INSERT_RESUME = 
        "INSERT INTO resumes (candidate_id, file_name, file_path, extracted_text, " +
        "extracted_skills, uploaded_at, updated_at, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_ID = 
        "SELECT r.id, r.candidate_id, r.file_name, r.file_path, r.extracted_text, " +
        "r.extracted_skills, r.uploaded_at, r.updated_at, r.active, c.full_name as candidate_name " +
        "FROM resumes r LEFT JOIN candidates c ON r.candidate_id = c.id WHERE r.id = ?";
    
    private static final String SELECT_BY_CANDIDATE = 
        "SELECT r.id, r.candidate_id, r.file_name, r.file_path, r.extracted_text, " +
        "r.extracted_skills, r.uploaded_at, r.updated_at, r.active, c.full_name as candidate_name " +
        "FROM resumes r LEFT JOIN candidates c ON r.candidate_id = c.id " +
        "WHERE r.candidate_id = ? AND r.active = true";
    
    private static final String UPDATE_RESUME = 
        "UPDATE resumes SET candidate_id = ?, file_name = ?, file_path = ?, " +
        "extracted_text = ?, extracted_skills = ?, updated_at = ?, active = ? WHERE id = ?";
    
    private static final String DELETE_RESUME = 
        "UPDATE resumes SET active = false, updated_at = ? WHERE id = ?";
    
    private static final String SELECT_ALL_ACTIVE = 
        "SELECT r.id, r.candidate_id, r.file_name, r.file_path, r.extracted_text, " +
        "r.extracted_skills, r.uploaded_at, r.updated_at, r.active, c.full_name as candidate_name " +
        "FROM resumes r LEFT JOIN candidates c ON r.candidate_id = c.id " +
        "WHERE r.active = true ORDER BY r.uploaded_at DESC";
    
    private static final String SEARCH_BY_CONTENT = 
        "SELECT r.id, r.candidate_id, r.file_name, r.file_path, r.extracted_text, " +
        "r.extracted_skills, r.uploaded_at, r.updated_at, r.active, c.full_name as candidate_name " +
        "FROM resumes r LEFT JOIN candidates c ON r.candidate_id = c.id " +
        "WHERE r.active = true AND (r.extracted_text LIKE ? OR r.extracted_skills LIKE ?) " +
        "ORDER BY r.uploaded_at DESC";
    
    private static final String UPDATE_SKILLS = 
        "UPDATE resumes SET extracted_skills = ?, updated_at = ? WHERE id = ?";
    
    private static final String EXISTS_BY_CANDIDATE = 
        "SELECT COUNT(*) FROM resumes WHERE candidate_id = ? AND active = true";

    public ResumeDAOImpl() {
        this.connectionManager = DatabaseConnectionManager.getInstance();
    }

    @Override
    public Long create(Resume resume) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(INSERT_RESUME, Statement.RETURN_GENERATED_KEYS);
            
            LocalDateTime now = LocalDateTime.now();
            
            statement.setLong(1, resume.getCandidateId());
            statement.setString(2, resume.getFileName());
            statement.setString(3, resume.getFilePath());
            statement.setString(4, resume.getExtractedText());
            statement.setString(5, resume.getExtractedSkills());
            statement.setTimestamp(6, Timestamp.valueOf(now));
            statement.setTimestamp(7, Timestamp.valueOf(now));
            statement.setBoolean(8, resume.isActive());
            
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows > 0) {
                resultSet = statement.getGeneratedKeys();
                if (resultSet.next()) {
                    Long generatedId = resultSet.getLong(1);
                    logger.info("Resume created successfully with ID: {}", generatedId);
                    return generatedId;
                }
            }
            
            return null;
            
        } catch (SQLException e) {
            logger.error("Error creating resume for candidate: {}", resume.getCandidateId(), e);
            return null;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<Resume> findById(Long id) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_ID);
            statement.setLong(1, id);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                Resume resume = mapResultSetToResume(resultSet);
                return Optional.of(resume);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding resume by ID: {}", id, e);
            return Optional.empty();
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<Resume> findByCandidateId(Long candidateId) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_CANDIDATE);
            statement.setLong(1, candidateId);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                Resume resume = mapResultSetToResume(resultSet);
                return Optional.of(resume);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding resume by candidate ID: {}", candidateId, e);
            return Optional.empty();
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean update(Resume resume) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(UPDATE_RESUME);
            
            statement.setLong(1, resume.getCandidateId());
            statement.setString(2, resume.getFileName());
            statement.setString(3, resume.getFilePath());
            statement.setString(4, resume.getExtractedText());
            statement.setString(5, resume.getExtractedSkills());
            statement.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            statement.setBoolean(7, resume.isActive());
            statement.setLong(8, resume.getId());
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Resume updated successfully with ID: {}", resume.getId());
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating resume with ID: {}", resume.getId(), e);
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
            statement = connection.prepareStatement(DELETE_RESUME);
            statement.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(2, id);
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Resume soft deleted successfully with ID: {}", id);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error deleting resume with ID: {}", id, e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    @Override
    public List<Resume> findAllActive() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Resume> resumes = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_ALL_ACTIVE);
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                Resume resume = mapResultSetToResume(resultSet);
                resumes.add(resume);
            }
            
            return resumes;
            
        } catch (SQLException e) {
            logger.error("Error finding all active resumes", e);
            return resumes;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<Resume> searchByContent(String searchTerm) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Resume> resumes = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SEARCH_BY_CONTENT);
            
            String searchPattern = "%" + searchTerm + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                Resume resume = mapResultSetToResume(resultSet);
                resumes.add(resume);
            }
            
            return resumes;
            
        } catch (SQLException e) {
            logger.error("Error searching resumes by content: {}", searchTerm, e);
            return resumes;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean updateExtractedSkills(Long resumeId, String extractedSkills) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(UPDATE_SKILLS);
            statement.setString(1, extractedSkills);
            statement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(3, resumeId);
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Resume skills updated successfully for ID: {}", resumeId);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating resume skills for ID: {}", resumeId, e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    @Override
    public boolean existsByCandidateId(Long candidateId) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(EXISTS_BY_CANDIDATE);
            statement.setLong(1, candidateId);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            
            return false;
            
        } catch (SQLException e) {
            logger.error("Error checking resume existence for candidate: {}", candidateId, e);
            return false;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    /**
     * Map ResultSet to Resume entity
     */
    private Resume mapResultSetToResume(ResultSet resultSet) throws SQLException {
        Resume resume = new Resume();
        resume.setId(resultSet.getLong("id"));
        resume.setCandidateId(resultSet.getLong("candidate_id"));
        resume.setFileName(resultSet.getString("file_name"));
        resume.setFilePath(resultSet.getString("file_path"));
        resume.setExtractedText(resultSet.getString("extracted_text"));
        resume.setExtractedSkills(resultSet.getString("extracted_skills"));
        
        Timestamp uploadedAt = resultSet.getTimestamp("uploaded_at");
        if (uploadedAt != null) {
            resume.setUploadedAt(uploadedAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            resume.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        resume.setActive(resultSet.getBoolean("active"));
        return resume;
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