package com.recruitment.dal.implementations;

import com.recruitment.dal.dao.InterviewDAO;
import com.recruitment.dal.connection.DatabaseConnectionManager;
import com.recruitment.entities.Interview;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Interview DAO Implementation
 * Handles all interview-related database operations
 */
public class InterviewDAOImpl implements InterviewDAO {
    private static final Logger logger = LoggerUtil.getLogger(InterviewDAOImpl.class);
    private final DatabaseConnectionManager connectionManager;

    // SQL Queries
    private static final String INSERT_INTERVIEW = 
        "INSERT INTO interviews (candidate_id, job_id, scheduled_date_time, interview_type, " +
        "status, notes, interviewer_name, created_at, updated_at, active) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_ID = 
        "SELECT i.id, i.candidate_id, i.job_id, i.scheduled_date_time, i.interview_type, " +
        "i.status, i.notes, i.interviewer_name, i.created_at, i.updated_at, i.active, " +
        "c.full_name as candidate_name, j.title as job_title " +
        "FROM interviews i " +
        "LEFT JOIN candidates c ON i.candidate_id = c.id " +
        "LEFT JOIN job_posts j ON i.job_id = j.id " +
        "WHERE i.id = ?";
    
    private static final String UPDATE_INTERVIEW = 
        "UPDATE interviews SET candidate_id = ?, job_id = ?, scheduled_date_time = ?, " +
        "interview_type = ?, status = ?, notes = ?, interviewer_name = ?, " +
        "updated_at = ?, active = ? WHERE id = ?";
    
    private static final String DELETE_INTERVIEW = 
        "UPDATE interviews SET active = false, updated_at = ? WHERE id = ?";
    
    private static final String SELECT_BY_CANDIDATE = 
        "SELECT i.id, i.candidate_id, i.job_id, i.scheduled_date_time, i.interview_type, " +
        "i.status, i.notes, i.interviewer_name, i.created_at, i.updated_at, i.active, " +
        "c.full_name as candidate_name, j.title as job_title " +
        "FROM interviews i " +
        "LEFT JOIN candidates c ON i.candidate_id = c.id " +
        "LEFT JOIN job_posts j ON i.job_id = j.id " +
        "WHERE i.candidate_id = ? AND i.active = true ORDER BY i.scheduled_date_time DESC";
    
    private static final String SELECT_BY_JOB = 
        "SELECT i.id, i.candidate_id, i.job_id, i.scheduled_date_time, i.interview_type, " +
        "i.status, i.notes, i.interviewer_name, i.created_at, i.updated_at, i.active, " +
        "c.full_name as candidate_name, j.title as job_title " +
        "FROM interviews i " +
        "LEFT JOIN candidates c ON i.candidate_id = c.id " +
        "LEFT JOIN job_posts j ON i.job_id = j.id " +
        "WHERE i.job_id = ? AND i.active = true ORDER BY i.scheduled_date_time DESC";
    
    private static final String SELECT_BY_STATUS = 
        "SELECT i.id, i.candidate_id, i.job_id, i.scheduled_date_time, i.interview_type, " +
        "i.status, i.notes, i.interviewer_name, i.created_at, i.updated_at, i.active, " +
        "c.full_name as candidate_name, j.title as job_title " +
        "FROM interviews i " +
        "LEFT JOIN candidates c ON i.candidate_id = c.id " +
        "LEFT JOIN job_posts j ON i.job_id = j.id " +
        "WHERE i.status = ? AND i.active = true ORDER BY i.scheduled_date_time DESC";
    
    private static final String SELECT_BY_DATE_RANGE = 
        "SELECT i.id, i.candidate_id, i.job_id, i.scheduled_date_time, i.interview_type, " +
        "i.status, i.notes, i.interviewer_name, i.created_at, i.updated_at, i.active, " +
        "c.full_name as candidate_name, j.title as job_title " +
        "FROM interviews i " +
        "LEFT JOIN candidates c ON i.candidate_id = c.id " +
        "LEFT JOIN job_posts j ON i.job_id = j.id " +
        "WHERE i.scheduled_date_time BETWEEN ? AND ? AND i.active = true " +
        "ORDER BY i.scheduled_date_time ASC";
    
    private static final String UPDATE_STATUS = 
        "UPDATE interviews SET status = ?, updated_at = ? WHERE id = ?";
    
    private static final String UPDATE_NOTES = 
        "UPDATE interviews SET notes = ?, updated_at = ? WHERE id = ?";

    public InterviewDAOImpl() {
        this.connectionManager = DatabaseConnectionManager.getInstance();
    }

    @Override
    public Long create(Interview interview) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(INSERT_INTERVIEW, Statement.RETURN_GENERATED_KEYS);
            
            LocalDateTime now = LocalDateTime.now();
            
            statement.setLong(1, interview.getCandidateId());
            statement.setLong(2, interview.getJobId());
            statement.setTimestamp(3, Timestamp.valueOf(interview.getScheduledDateTime()));
            statement.setString(4, interview.getInterviewType());
            statement.setString(5, interview.getStatus());
            statement.setString(6, interview.getNotes());
            statement.setString(7, interview.getInterviewerName());
            statement.setTimestamp(8, Timestamp.valueOf(now));
            statement.setTimestamp(9, Timestamp.valueOf(now));
            statement.setBoolean(10, interview.isActive());
            
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows > 0) {
                resultSet = statement.getGeneratedKeys();
                if (resultSet.next()) {
                    Long generatedId = resultSet.getLong(1);
                    logger.info("Interview created successfully with ID: {}", generatedId);
                    return generatedId;
                }
            }
            
            return null;
            
        } catch (SQLException e) {
            logger.error("Error creating interview for candidate: {} and job: {}", 
                        interview.getCandidateId(), interview.getJobId(), e);
            return null;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<Interview> findById(Long id) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_ID);
            statement.setLong(1, id);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                Interview interview = mapResultSetToInterview(resultSet);
                return Optional.of(interview);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding interview by ID: {}", id, e);
            return Optional.empty();
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean update(Interview interview) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(UPDATE_INTERVIEW);
            
            statement.setLong(1, interview.getCandidateId());
            statement.setLong(2, interview.getJobId());
            statement.setTimestamp(3, Timestamp.valueOf(interview.getScheduledDateTime()));
            statement.setString(4, interview.getInterviewType());
            statement.setString(5, interview.getStatus());
            statement.setString(6, interview.getNotes());
            statement.setString(7, interview.getInterviewerName());
            statement.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
            statement.setBoolean(9, interview.isActive());
            statement.setLong(10, interview.getId());
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Interview updated successfully with ID: {}", interview.getId());
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating interview with ID: {}", interview.getId(), e);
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
            statement = connection.prepareStatement(DELETE_INTERVIEW);
            statement.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(2, id);
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Interview soft deleted successfully with ID: {}", id);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error deleting interview with ID: {}", id, e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    @Override
    public List<Interview> findByCandidateId(Long candidateId) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Interview> interviews = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_CANDIDATE);
            statement.setLong(1, candidateId);
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                Interview interview = mapResultSetToInterview(resultSet);
                interviews.add(interview);
            }
            
            return interviews;
            
        } catch (SQLException e) {
            logger.error("Error finding interviews by candidate ID: {}", candidateId, e);
            return interviews;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<Interview> findByJobId(Long jobId) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Interview> interviews = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_JOB);
            statement.setLong(1, jobId);
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                Interview interview = mapResultSetToInterview(resultSet);
                interviews.add(interview);
            }
            
            return interviews;
            
        } catch (SQLException e) {
            logger.error("Error finding interviews by job ID: {}", jobId, e);
            return interviews;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<Interview> findByStatus(String status) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Interview> interviews = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_STATUS);
            statement.setString(1, status);
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                Interview interview = mapResultSetToInterview(resultSet);
                interviews.add(interview);
            }
            
            return interviews;
            
        } catch (SQLException e) {
            logger.error("Error finding interviews by status: {}", status, e);
            return interviews;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public List<Interview> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Interview> interviews = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_DATE_RANGE);
            statement.setTimestamp(1, Timestamp.valueOf(startDate));
            statement.setTimestamp(2, Timestamp.valueOf(endDate));
            
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                Interview interview = mapResultSetToInterview(resultSet);
                interviews.add(interview);
            }
            
            return interviews;
            
        } catch (SQLException e) {
            logger.error("Error finding interviews by date range: {} to {}", startDate, endDate, e);
            return interviews;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean updateStatus(Long interviewId, String status) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(UPDATE_STATUS);
            statement.setString(1, status);
            statement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(3, interviewId);
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Interview status updated successfully for ID: {} to {}", interviewId, status);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating interview status for ID: {}", interviewId, e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    @Override
    public boolean updateNotes(Long interviewId, String notes) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(UPDATE_NOTES);
            statement.setString(1, notes);
            statement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            statement.setLong(3, interviewId);
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Interview notes updated successfully for ID: {}", interviewId);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating interview notes for ID: {}", interviewId, e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    /**
     * Map ResultSet to Interview entity
     */
    private Interview mapResultSetToInterview(ResultSet resultSet) throws SQLException {
        Interview interview = new Interview();
        interview.setId(resultSet.getLong("id"));
        interview.setCandidateId(resultSet.getLong("candidate_id"));
        interview.setJobId(resultSet.getLong("job_id"));
        
        Timestamp scheduledDateTime = resultSet.getTimestamp("scheduled_date_time");
        if (scheduledDateTime != null) {
            interview.setScheduledDateTime(scheduledDateTime.toLocalDateTime());
        }
        
        interview.setInterviewType(resultSet.getString("interview_type"));
        interview.setStatus(resultSet.getString("status"));
        interview.setNotes(resultSet.getString("notes"));
        interview.setInterviewerName(resultSet.getString("interviewer_name"));
        
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            interview.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            interview.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        interview.setActive(resultSet.getBoolean("active"));
        return interview;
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