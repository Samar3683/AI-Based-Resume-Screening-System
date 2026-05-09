package com.recruitment.business.interfaces;

import com.recruitment.dto.UserDTO;

/**
 * Authentication Service interface
 * Follows interface segregation principle for authentication operations
 */
public interface AuthenticationService {
    
    /**
     * Authenticate user with username and password
     * @param username User's username
     * @param password User's plain text password
     * @return UserDTO if authentication successful, null otherwise
     */
    UserDTO authenticate(String username, String password);
    
    /**
     * Create new user account
     * @param username Unique username
     * @param password Plain text password
     * @param role User role
     * @return UserDTO if creation successful, null otherwise
     */
    UserDTO createUser(String username, String password, String role);
    
    /**
     * Change user password
     * @param userId User ID
     * @param currentPassword Current password for verification
     * @param newPassword New password
     * @return true if password changed successfully
     */
    boolean changePassword(Long userId, String currentPassword, String newPassword);
    
    /**
     * Validate password strength
     * @param password Password to validate
     * @return true if password meets requirements
     */
    boolean isValidPassword(String password);
    
    /**
     * Check if username is available
     * @param username Username to check
     * @return true if username is available
     */
    boolean isUsernameAvailable(String username);
    
    /**
     * Logout user (cleanup session data)
     * @param userId User ID to logout
     */
    void logout(Long userId);
}