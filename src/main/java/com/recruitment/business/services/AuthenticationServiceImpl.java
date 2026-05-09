package com.recruitment.business.services;

import com.recruitment.business.interfaces.AuthenticationService;
import com.recruitment.business.validators.PasswordValidator;
import com.recruitment.dal.dao.UserDAO;
import com.recruitment.dto.UserDTO;
import com.recruitment.entities.User;
import com.recruitment.utilities.LoggerUtil;
import com.recruitment.utilities.PasswordUtil;
import org.slf4j.Logger;

/**
 * Authentication Service Implementation
 * Handles user authentication and password management with proper security
 */
public class AuthenticationServiceImpl implements AuthenticationService {
    private static final Logger logger = LoggerUtil.getLogger(AuthenticationServiceImpl.class);
    
    private final UserDAO userDAO;
    private final PasswordValidator passwordValidator;

    public AuthenticationServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
        this.passwordValidator = new PasswordValidator();
    }

    @Override
    public UserDTO authenticate(String username, String password) {
        if (username == null || password == null || username.trim().isEmpty()) {
            logger.warn("Authentication attempt with null or empty credentials");
            return null;
        }

        try {
            var userOptional = userDAO.findByUsername(username.trim());
            
            if (userOptional.isEmpty()) {
                logger.warn("Authentication failed: User not found - {}", username);
                return null;
            }

            User user = userOptional.get();
            
            if (!user.isActive()) {
                logger.warn("Authentication failed: User account inactive - {}", username);
                return null;
            }

            if (PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                logger.info("User authenticated successfully: {}", username);
                return convertToDTO(user);
            } else {
                logger.warn("Authentication failed: Invalid password for user - {}", username);
                return null;
            }

        } catch (Exception e) {
            logger.error("Authentication error for user: {}", username, e);
            return null;
        }
    }

    @Override
    public UserDTO createUser(String username, String password, String role) {
        if (!validateUserCreationData(username, password, role)) {
            return null;
        }

        try {
            if (userDAO.existsByUsername(username.trim())) {
                logger.warn("User creation failed: Username already exists - {}", username);
                return null;
            }

            String hashedPassword = PasswordUtil.hashPassword(password);
            User user = new User(username.trim(), hashedPassword, role.toUpperCase());
            
            Long userId = userDAO.create(user);
            
            if (userId != null) {
                user.setId(userId);
                logger.info("User created successfully: {} with role: {}", username, role);
                return convertToDTO(user);
            } else {
                logger.error("Failed to create user: {}", username);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error creating user: {}", username, e);
            return null;
        }
    }

    @Override
    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        if (userId == null || currentPassword == null || newPassword == null) {
            logger.warn("Password change attempt with null parameters");
            return false;
        }

        if (!isValidPassword(newPassword)) {
            logger.warn("Password change failed: New password doesn't meet requirements");
            return false;
        }

        try {
            var userOptional = userDAO.findById(userId);
            
            if (userOptional.isEmpty()) {
                logger.warn("Password change failed: User not found with ID - {}", userId);
                return false;
            }

            User user = userOptional.get();
            
            if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
                logger.warn("Password change failed: Current password incorrect for user ID - {}", userId);
                return false;
            }

            String newHashedPassword = PasswordUtil.hashPassword(newPassword);
            boolean success = userDAO.updatePassword(userId, newHashedPassword);
            
            if (success) {
                logger.info("Password changed successfully for user ID: {}", userId);
            }
            
            return success;

        } catch (Exception e) {
            logger.error("Error changing password for user ID: {}", userId, e);
            return false;
        }
    }

    @Override
    public boolean isValidPassword(String password) {
        return passwordValidator.isValid(password);
    }

    @Override
    public boolean isUsernameAvailable(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        try {
            return !userDAO.existsByUsername(username.trim());
        } catch (Exception e) {
            logger.error("Error checking username availability: {}", username, e);
            return false;
        }
    }

    @Override
    public void logout(Long userId) {
        if (userId != null) {
            logger.info("User logged out: {}", userId);
            // Additional cleanup logic can be added here
            // such as invalidating sessions, clearing cache, etc.
        }
    }

    /**
     * Validate user creation data
     * @param username Username to validate
     * @param password Password to validate
     * @param role Role to validate
     * @return true if all data is valid
     */
    private boolean validateUserCreationData(String username, String password, String role) {
        if (username == null || username.trim().isEmpty()) {
            logger.warn("User creation validation failed: Username is null or empty");
            return false;
        }

        if (password == null || !isValidPassword(password)) {
            logger.warn("User creation validation failed: Invalid password");
            return false;
        }

        if (role == null || role.trim().isEmpty()) {
            logger.warn("User creation validation failed: Role is null or empty");
            return false;
        }

        return true;
    }

    /**
     * Convert User entity to UserDTO
     * @param user User entity
     * @return UserDTO
     */
    private UserDTO convertToDTO(User user) {
        return new UserDTO(
            user.getId(),
            user.getUsername(),
            user.getRole(),
            user.getCreatedAt(),
            user.isActive()
        );
    }
}