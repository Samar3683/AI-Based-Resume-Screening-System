package com.recruitment.dal.implementations;

import com.recruitment.dal.dao.CandidateDAO;
import com.recruitment.dal.connection.DatabaseConnectionManager;
import com.recruitment.entities.Candidate;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Candidate DAO Implementation
 * Handles all candidate-related database operations
 */
public class CandidateDAOImpl implements CandidateDAO {
    private static final Logger logger = LoggerUtil.getLogger(CandidateDAOImpl.class);
    private final DatabaseConnectionManager connectionManager;

    // SQL Queries
    private static final String INSERT_CANDIDATE = 
        "INSERT INTO candidates (full_name, email, phone, education, years_experience, " +
        "current_position, skills, location, created_at, updated_at, active) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_ID = 
        "SELECT id, full_name, email, phone, education, years_experience, current_position, " +
        "skills, location, created_at, updated_at, active FROM candidates WHERE id = ?";
    
    private static final String SELECT_BY_EMAIL = 
        "SELECT id, full_name, email, phone, education, years_experience, current_position, " +
        "skills, location, created_at, updated_at, active FROM candidates WHERE email = ?";
    
    private static final String UPDATE_CANDIDATE = 
        "UPDATE candidates SET full_name = ?, email = ?, phone = ?, education = ?, " +
        "years_experience = ?, current_position = ?, skills = ?, location = ?, " +
        "updated_at = ?, active = ? WHERE id = ?";
    
    private static final String DELETE_CANDIDATE = 
        "UPDATE candidates SET active = false, updated_at = ? WHERE id = ?";
    
    private static final String SELECT_ALL_ACTIVE = 
        "SELECT id, full_name, email, phone, education, years_experience, current_position, " +
        "skills, location, created_at, updated_at, active FROM candidates WHERE active = true " +
        "ORDER BY created_at DESC";
    
    private static final String SEARCH_CANDIDATES = 
        "SELECT id, full_name, email, phone, education, years_experience, current_position, " +
        "skills, location, created_at, updated_at, active FROM candidates " +
        "WHERE active = true AND (full_name LIKE ? OR email LIKE ? OR skills LIKE ? OR " +
        "current_position LIKE ? OR education LIKE ?) ORDER BY created_at DESC";
    
    private static final String EXISTS_BY_EMAIL = 
        "SELECT COUNT(*) FROM candidates WHERE email = ? AND active = true";

    public CandidateDAOImpl() {
        this.connectionManager = DatabaseConnectionManager.getInstance();
    }

    @Override
    public Long create(Candidate candidate) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(INSERT_CANDIDATE, Statement.RETURN_GENERATED_KEYS);
            
            LocalDateTime now = LocalDateTime.now();
            
            statement.setString(1, candidate.getFullName());
            statement.setString(2, candidate.getEmail());
            statement.setString(3, candidate.getPhone());
            statement.setString(4, candidate.getEducation());
            statement.setObject(5, candidate.getYearsExperience());
            statement.setString(6, candidate.getCurrentPosition());
            statement.setString(7, candidate.getSkills());
            statement.setString(8, candidate.getLocation());
            statement.setTimestamp(9, Timestamp.valueOf(now));
            statement.setTimestamp(10, Timestamp.valueOf(now));
            statement.setBoolean(11, candidate.isActive());
            
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows > 0) {
                resultSet = statement.getGeneratedKeys();
                if (resultSet.next()) {
                    Long generatedId = resultSet.getLong(1);
                    logger.info("Candidate created successfully with ID: {}", generatedId);
                    return generatedId;
                }
            }
            
            return null;
            
        } catch (SQLException e) {
            logger.error("Error creating candidate: {}", candidate.getEmail(), e);
            return null;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<Candidate> findById(Long id) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_ID);
            statement.setLong(1, id);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                Candidate candidate = mapResultSetToCandidate(resultSet);
                return Optional.of(candidate);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding candidate by ID: {}", id, e);
            return Optional.empty();
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<Candidate> findByEmail(String email) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_EMAIL);
            statement.setString(1, email);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                Candidate candidate = mapResultSetToCandidate(resultSet);
                return Optional.of(candidate);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding candidate by email: {}", email, e);
            return Optional.empty();
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean update(Candidate candidate) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(UPDATE_CANDIDATE);
            
            statement.setString(1, candidate.getFullName());
            statement.setString(2, candidate.getEmail());
            statement.setString(3, candidate.getPhone());
            statement.setString(4, candidate.getEducation());
            statement.setObject(5, candidate.getYearsExperience());
            statement.setString(6, candidate.getCurrentPosition());
            statement.setString(7, candidate.getSkills());
            statement.setString(8, candidate.getLocation());
            statement.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            statement.setBoolean(10, candidate.isActive());
            statement.setLong(11, candidate.getId());
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Candidate updated successfully: {}", candidate.getEmail());
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating candidate: {}", candidate.getEmail(), e);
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
            statement = connection.prepareStatement(DELETE_CANDIDATE);
            statement.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(2, id);
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Candidate soft deleted successfully with ID: {}", id);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error deleting candidate with ID: {}", id, e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    @Override
    public List<Candidate> findAllActive() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Candidate> candidates = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_ALL_ACTIVE);
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                Candidate candidate = mapResultSetToCandidate(resultSet);
                candidates.add(candidate);
            }
            
            return candidates;
            
        } catch (SQLException e) {
            logger.error("Error finding all active candidates", e);
            return candidates;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<Candidate> searchCandidates(String searchTerm) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Candidate> candidates = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SEARCH_CANDIDATES);
            
            String searchPattern = "%" + searchTerm + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);
            statement.setString(4, searchPattern);
            statement.setString(5, searchPattern);
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                Candidate candidate = mapResultSetToCandidate(resultSet);
                candidates.add(candidate);
            }
            
            return candidates;
            
        } catch (SQLException e) {
            logger.error("Error searching candidates with term: {}", searchTerm, e);
            return candidates;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(EXISTS_BY_EMAIL);
            statement.setString(1, email);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            
            return false;
            
        } catch (SQLException e) {
            logger.error("Error checking email existence: {}", email, e);
            return false;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public long getActiveCount() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement("SELECT COUNT(*) FROM candidates WHERE active = true");
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            
            return 0;
            
        } catch (SQLException e) {
            logger.error("Error getting active candidates count", e);
            return 0;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<Candidate> findByExperienceRange(int minExperience, int maxExperience) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Candidate> candidates = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            String sql = "SELECT id, full_name, email, phone, education, years_experience, " +
                        "current_position, skills, location, created_at, updated_at, active " +
                        "FROM candidates WHERE active = true AND years_experience BETWEEN ? AND ? " +
                        "ORDER BY years_experience DESC";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, minExperience);
            statement.setInt(2, maxExperience);
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                Candidate candidate = mapResultSetToCandidate(resultSet);
                candidates.add(candidate);
            }
            
            return candidates;
            
        } catch (SQLException e) {
            logger.error("Error finding candidates by experience range: {}-{}", minExperience, maxExperience, e);
            return candidates;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    /**
     * Map ResultSet to Candidate entity
     */
    private Candidate mapResultSetToCandidate(ResultSet resultSet) throws SQLException {
        Candidate candidate = new Candidate();
        candidate.setId(resultSet.getLong("id"));
        candidate.setFullName(resultSet.getString("full_name"));
        candidate.setEmail(resultSet.getString("email"));
        candidate.setPhone(resultSet.getString("phone"));
        candidate.setEducation(resultSet.getString("education"));
        
        Object yearsExp = resultSet.getObject("years_experience");
        if (yearsExp != null) {
            candidate.setYearsExperience((Integer) yearsExp);
        }
        
        candidate.setCurrentPosition(resultSet.getString("current_position"));
        candidate.setSkills(resultSet.getString("skills"));
        candidate.setLocation(resultSet.getString("location"));
        
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            candidate.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            candidate.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        candidate.setActive(resultSet.getBoolean("active"));
        return candidate;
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