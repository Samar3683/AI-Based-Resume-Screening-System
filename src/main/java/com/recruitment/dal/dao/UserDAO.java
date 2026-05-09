package com.recruitment.dal.dao;

import com.recruitment.entities.User;
import java.util.List;
import java.util.Optional;

/**
 * User Data Access Object interface
 * Follows interface segregation principle
 */
public interface UserDAO {
    
    /**
     * Create a new user
     * @param user User entity to create
     * @return Generated user ID
     */
    Long create(User user);
    
    /**
     * Find user by ID
     * @param id User ID
     * @return Optional User entity
     */
    Optional<User> findById(Long id);
    
    /**
     * Find user by username
     * @param username Username to search
     * @return Optional User entity
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Update existing user
     * @param user User entity with updated data
     * @return true if update successful
     */
    boolean update(User user);
    
    /**
     * Delete user by ID
     * @param id User ID to delete
     * @return true if deletion successful
     */
    boolean delete(Long id);
    
    /**
     * Get all active users
     * @return List of active users
     */
    List<User> findAllActive();
    
    /**
     * Check if username exists
     * @param username Username to check
     * @return true if username exists
     */
    boolean existsByUsername(String username);
    
    /**
     * Update user password
     * @param userId User ID
     * @param newPasswordHash New password hash
     * @return true if update successful
     */
    boolean updatePassword(Long userId, String newPasswordHash);
}