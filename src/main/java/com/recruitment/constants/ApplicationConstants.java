package com.recruitment.constants;

/**
 * Application-wide constants following clean code principles
 * Eliminates magic numbers and strings throughout the system
 */
public final class ApplicationConstants {
    
    // Database Configuration - MySQL with WAMP
    public static final String DB_URL = "jdbc:mysql://localhost:3306/recruitment_db?allowPublicKeyRetrieval=true&useSSL=false";
    public static final String DB_USERNAME = "root";
    public static final String DB_PASSWORD = ""; // Default WAMP password is empty
    public static final int DB_CONNECTION_TIMEOUT = 30;
    public static final int DB_MAX_POOL_SIZE = 20;
    
    // File Processing
    public static final String[] SUPPORTED_RESUME_FORMATS = {".pdf", ".docx", ".doc"};
    public static final long MAX_FILE_SIZE_MB = 10;
    public static final String UPLOAD_DIRECTORY = "uploads/resumes/";
    public static final String REPORTS_DIRECTORY = "reports/";
    
    // Scoring Constants
    public static final double SKILLS_WEIGHT = 0.40;
    public static final double EXPERIENCE_WEIGHT = 0.30;
    public static final double EDUCATION_WEIGHT = 0.20;
    public static final double CERTIFICATION_WEIGHT = 0.10;
    public static final int MAX_SCORE = 100;
    public static final int MIN_SCORE = 0;
    
    // UI Constants
    public static final int WINDOW_WIDTH = 1200;
    public static final int WINDOW_HEIGHT = 800;
    public static final int TABLE_ROW_HEIGHT = 25;
    public static final int FORM_FIELD_HEIGHT = 30;
    
    // Validation Rules
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_USERNAME_LENGTH = 50;
    public static final int MAX_EMAIL_LENGTH = 100;
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    
    // Business Rules
    public static final int MIN_EXPERIENCE_YEARS = 0;
    public static final int MAX_EXPERIENCE_YEARS = 50;
    public static final int INTERVIEW_ADVANCE_DAYS = 1;
    
    // System Messages
    public static final String SUCCESS_MESSAGE = "Operation completed successfully";
    public static final String ERROR_MESSAGE = "An error occurred. Please try again.";
    public static final String VALIDATION_ERROR = "Please check your input and try again";
    public static final String UNAUTHORIZED_ACCESS = "Unauthorized access attempt";
    
    // Roles
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_HR = "HR";
    public static final String ROLE_RECRUITER = "RECRUITER";
    
    private ApplicationConstants() {
        // Prevent instantiation
    }
}