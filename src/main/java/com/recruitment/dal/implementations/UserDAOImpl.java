package com.recruitment.dal.implementations;

import com.recruitment.dal.dao.UserDAO;
import com.recruitment.dal.connection.DatabaseConnectionManager;
import com.recruitment.entities.User;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * User DAO Implementation
 * Handles all user-related database operations with proper SQL injection prevention
 */
public class UserDAOImpl implements UserDAO {
    private static final Logger logger = LoggerUtil.getLogger(UserDAOImpl.class);
    private final DatabaseConnectionManager connectionManager;

    // SQL Queries as constants to avoid magic strings
    private static final String INSERT_USER = 
        "INSERT INTO users (username, password_hash, role, created_at, active) VALUES (?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_ID = 
        "SELECT id, username, password_hash, role, created_at, active FROM users WHERE id = ?";
    
    private static final String SELECT_BY_USERNAME = 
        "SELECT id, username, password_hash, role, created_at, active FROM users WHERE username = ?";
    
    private static final String UPDATE_USER = 
        "UPDATE users SET username = ?, role = ?, active = ? WHERE id = ?";
    
    private static final String DELETE_USER = 
        "UPDATE users SET active = false WHERE id = ?";
    
    private static final String SELECT_ALL_ACTIVE = 
        "SELECT id, username, password_hash, role, created_at, active FROM users WHERE active = true";
    
    private static final String EXISTS_BY_USERNAME = 
        "SELECT COUNT(*) FROM users WHERE username = ? AND active = true";
    
    private static final String UPDATE_PASSWORD = 
        "UPDATE users SET password_hash = ? WHERE id = ?";

    public UserDAOImpl() {
        this.connectionManager = DatabaseConnectionManager.getInstance();
    }

    @Override
    public Long create(User user) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS);
            
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getRole());
            statement.setTimestamp(4, Timestamp.valueOf(user.getCreatedAt()));
            statement.setBoolean(5, user.isActive());
            
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows > 0) {
                resultSet = statement.getGeneratedKeys();
                if (resultSet.next()) {
                    Long generatedId = resultSet.getLong(1);
                    logger.info("User created successfully with ID: {}", generatedId);
                    return generatedId;
                }
            }
            
            return null;
            
        } catch (SQLException e) {
            logger.error("Error creating user: {}", user.getUsername(), e);
            return null;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_ID);
            statement.setLong(1, id);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                User user = mapResultSetToUser(resultSet);
                return Optional.of(user);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding user by ID: {}", id, e);
            return Optional.empty();
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_BY_USERNAME);
            statement.setString(1, username);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                User user = mapResultSetToUser(resultSet);
                return Optional.of(user);
            }
            
            return Optional.empty();
            
        } catch (SQLException e) {
            logger.error("Error finding user by username: {}", username, e);
            return Optional.empty();
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean update(User user) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(UPDATE_USER);
            
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getRole());
            statement.setBoolean(3, user.isActive());
            statement.setLong(4, user.getId());
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("User updated successfully: {}", user.getUsername());
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating user: {}", user.getUsername(), e);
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
            statement = connection.prepareStatement(DELETE_USER);
            statement.setLong(1, id);
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("User soft deleted successfully with ID: {}", id);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error deleting user with ID: {}", id, e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    @Override
    public List<User> findAllActive() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<User> users = new ArrayList<>();

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(SELECT_ALL_ACTIVE);
            resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                User user = mapResultSetToUser(resultSet);
                users.add(user);
            }
            
            return users;
            
        } catch (SQLException e) {
            logger.error("Error finding all active users", e);
            return users;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(EXISTS_BY_USERNAME);
            statement.setString(1, username);
            
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
            
            return false;
            
        } catch (SQLException e) {
            logger.error("Error checking username existence: {}", username, e);
            return false;
        } finally {
            closeResources(resultSet, statement, connection);
        }
    }

    @Override
    public boolean updatePassword(Long userId, String newPasswordHash) {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = connectionManager.getConnection();
            statement = connection.prepareStatement(UPDATE_PASSWORD);
            
            statement.setString(1, newPasswordHash);
            statement.setLong(2, userId);
            
            int affectedRows = statement.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Password updated successfully for user ID: {}", userId);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating password for user ID: {}", userId, e);
            return false;
        } finally {
            closeResources(null, statement, connection);
        }
    }

    /**
     * Map ResultSet to User entity
     * @param resultSet ResultSet from database query
     * @return User entity
     * @throws SQLException if mapping fails
     */
    private User mapResultSetToUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setId(resultSet.getLong("id"));
        user.setUsername(resultSet.getString("username"));
        user.setPasswordHash(resultSet.getString("password_hash"));
        user.setRole(resultSet.getString("role"));
        
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        user.setActive(resultSet.getBoolean("active"));
        return user;
    }

    /**
     * Close database resources safely
     * @param resultSet ResultSet to close
     * @param statement PreparedStatement to close
     * @param connection Connection to return to pool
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