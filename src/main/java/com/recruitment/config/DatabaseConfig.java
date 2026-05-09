package com.recruitment.config;

import com.recruitment.constants.ApplicationConstants;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database Configuration and Schema Setup
 * Handles database initialization and table creation
 */
public class DatabaseConfig {
    private static final Logger logger = LoggerUtil.getLogger(DatabaseConfig.class);

    /**
     * Initialize database schema
     * Creates all required tables if they don't exist
     */
    public static void initializeDatabase() {
        try {
            logger.info("Initializing database schema...");
            
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Create database if it doesn't exist
            createDatabaseIfNotExists();
            
            // Create tables
            createTables();
            
            logger.info("Database schema initialization completed successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize database schema", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    /**
     * Create database if it doesn't exist
     */
    private static void createDatabaseIfNotExists() throws SQLException {
        String baseUrl = ApplicationConstants.DB_URL.substring(0, ApplicationConstants.DB_URL.lastIndexOf('/'));
        
        try (Connection connection = DriverManager.getConnection(
                baseUrl + "?allowPublicKeyRetrieval=true&useSSL=false",
                ApplicationConstants.DB_USERNAME,
                ApplicationConstants.DB_PASSWORD);
             Statement statement = connection.createStatement()) {
            
            // Create database if it doesn't exist
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS recruitment_db");
            logger.info("Database 'recruitment_db' is ready");
        }
    }

    /**
     * Create all required tables
     */
    private static void createTables() throws SQLException {
        try (Connection connection = DriverManager.getConnection(
                ApplicationConstants.DB_URL,
                ApplicationConstants.DB_USERNAME,
                ApplicationConstants.DB_PASSWORD);
             Statement statement = connection.createStatement()) {

            // Create users table
            statement.executeUpdate(CREATE_USERS_TABLE);
            logger.info("Users table created/verified");

            // Create candidates table
            statement.executeUpdate(CREATE_CANDIDATES_TABLE);
            logger.info("Candidates table created/verified");

            // Create job_posts table
            statement.executeUpdate(CREATE_JOB_POSTS_TABLE);
            logger.info("Job posts table created/verified");

            // Create interviews table
            statement.executeUpdate(CREATE_INTERVIEWS_TABLE);
            logger.info("Interviews table created/verified");

            // Create resumes table
            statement.executeUpdate(CREATE_RESUMES_TABLE);
            logger.info("Resumes table created/verified");

            // Create skills table
            statement.executeUpdate(CREATE_SKILLS_TABLE);
            logger.info("Skills table created/verified");
            
            // Insert sample data
            insertSampleData(statement);
        }
    }
    
    /**
     * Insert sample data for testing
     */
    private static void insertSampleData(Statement statement) throws SQLException {
        try {
            // Insert sample admin user (password: admin123)
            statement.executeUpdate("""
                INSERT IGNORE INTO users (username, password_hash, role) VALUES 
                ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci/AB2tqC/ho/Ly6wkqeUVlMbMkqjm', 'ADMIN')
                """);
            
            // Insert sample HR user (password: hr123)
            statement.executeUpdate("""
                INSERT IGNORE INTO users (username, password_hash, role) VALUES 
                ('hr_manager', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci/AB2tqC/ho/Ly6wkqeUVlMbMkqjm', 'HR')
                """);
            
            // Insert sample candidates
            statement.executeUpdate("""
                INSERT IGNORE INTO candidates (full_name, email, phone, education, years_experience, current_position, skills, location) VALUES 
                ('John Doe', 'john.doe@email.com', '+1234567890', 'BS Computer Science', 5, 'Senior Developer', 'Java, Spring, MySQL, React', 'New York'),
                ('Jane Smith', 'jane.smith@email.com', '+1234567891', 'MS Software Engineering', 3, 'Full Stack Developer', 'Python, Django, PostgreSQL, Vue.js', 'California'),
                ('Mike Johnson', 'mike.johnson@email.com', '+1234567892', 'BS Information Technology', 7, 'Tech Lead', 'Java, Microservices, AWS, Docker', 'Texas')
                """);
            
            // Insert sample job posts
            statement.executeUpdate("""
                INSERT IGNORE INTO job_posts (title, description, department, required_skills, minimum_experience, location, employment_type, salary_range, posted_by) VALUES 
                ('Senior Java Developer', 'Looking for experienced Java developer with Spring framework knowledge', 'Engineering', 'Java, Spring, MySQL, REST APIs', 4, 'New York', 'FULL_TIME', '$80,000 - $120,000', 1),
                ('Full Stack Developer', 'Full stack developer position for web application development', 'Engineering', 'JavaScript, React, Node.js, MongoDB', 2, 'California', 'FULL_TIME', '$70,000 - $100,000', 1),
                ('DevOps Engineer', 'DevOps engineer for cloud infrastructure management', 'Operations', 'AWS, Docker, Kubernetes, Jenkins', 3, 'Remote', 'FULL_TIME', '$90,000 - $130,000', 1)
                """);
            
            // Insert sample skills
            statement.executeUpdate("""
                INSERT IGNORE INTO skills (skill_name, category, description) VALUES 
                ('Java', 'Programming Language', 'Object-oriented programming language'),
                ('Spring', 'Framework', 'Java application framework'),
                ('MySQL', 'Database', 'Relational database management system'),
                ('React', 'Frontend Framework', 'JavaScript library for building user interfaces'),
                ('AWS', 'Cloud Platform', 'Amazon Web Services cloud computing platform'),
                ('Docker', 'Containerization', 'Platform for developing, shipping, and running applications')
                """);
            
            logger.info("Sample data inserted successfully");
            
        } catch (SQLException e) {
            logger.warn("Some sample data may already exist: {}", e.getMessage());
        }
    }

    // SQL DDL statements
    private static final String CREATE_USERS_TABLE = """
        CREATE TABLE IF NOT EXISTS users (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            username VARCHAR(50) NOT NULL UNIQUE,
            password_hash VARCHAR(255) NOT NULL,
            role VARCHAR(20) NOT NULL,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            active BOOLEAN DEFAULT TRUE,
            INDEX idx_username (username),
            INDEX idx_active (active)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """;

    private static final String CREATE_CANDIDATES_TABLE = """
        CREATE TABLE IF NOT EXISTS candidates (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            full_name VARCHAR(100) NOT NULL,
            email VARCHAR(100) NOT NULL UNIQUE,
            phone VARCHAR(20),
            education TEXT,
            years_experience INT,
            current_position VARCHAR(100),
            skills TEXT,
            location VARCHAR(100),
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            active BOOLEAN DEFAULT TRUE,
            INDEX idx_email (email),
            INDEX idx_active (active),
            INDEX idx_experience (years_experience),
            FULLTEXT idx_skills (skills)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """;

    private static final String CREATE_JOB_POSTS_TABLE = """
        CREATE TABLE IF NOT EXISTS job_posts (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            title VARCHAR(100) NOT NULL,
            description TEXT NOT NULL,
            department VARCHAR(50) NOT NULL,
            required_skills TEXT,
            minimum_experience INT,
            location VARCHAR(100),
            employment_type VARCHAR(20),
            salary_range VARCHAR(50),
            posted_by BIGINT NOT NULL,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            active BOOLEAN DEFAULT TRUE,
            INDEX idx_title (title),
            INDEX idx_department (department),
            INDEX idx_active (active),
            INDEX idx_posted_by (posted_by),
            FULLTEXT idx_description_skills (description, required_skills),
            FOREIGN KEY (posted_by) REFERENCES users(id)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """;

    private static final String CREATE_INTERVIEWS_TABLE = """
        CREATE TABLE IF NOT EXISTS interviews (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            candidate_id BIGINT NOT NULL,
            job_id BIGINT NOT NULL,
            scheduled_date_time TIMESTAMP NOT NULL,
            interview_type VARCHAR(20) NOT NULL,
            status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
            notes TEXT,
            interviewer_name VARCHAR(100),
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            active BOOLEAN DEFAULT TRUE,
            INDEX idx_candidate (candidate_id),
            INDEX idx_job (job_id),
            INDEX idx_status (status),
            INDEX idx_scheduled_date (scheduled_date_time),
            INDEX idx_active (active),
            FOREIGN KEY (candidate_id) REFERENCES candidates(id),
            FOREIGN KEY (job_id) REFERENCES job_posts(id)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """;

    private static final String CREATE_RESUMES_TABLE = """
        CREATE TABLE IF NOT EXISTS resumes (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            candidate_id BIGINT NOT NULL,
            file_name VARCHAR(255) NOT NULL,
            file_path VARCHAR(500) NOT NULL,
            extracted_text LONGTEXT,
            extracted_skills TEXT,
            uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
            active BOOLEAN DEFAULT TRUE,
            INDEX idx_candidate (candidate_id),
            INDEX idx_active (active),
            FULLTEXT idx_extracted_text (extracted_text),
            FULLTEXT idx_extracted_skills (extracted_skills),
            FOREIGN KEY (candidate_id) REFERENCES candidates(id)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """;

    private static final String CREATE_SKILLS_TABLE = """
        CREATE TABLE IF NOT EXISTS skills (
            id BIGINT AUTO_INCREMENT PRIMARY KEY,
            skill_name VARCHAR(50) NOT NULL UNIQUE,
            category VARCHAR(30),
            description TEXT,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            active BOOLEAN DEFAULT TRUE,
            INDEX idx_skill_name (skill_name),
            INDEX idx_category (category),
            INDEX idx_active (active)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """;
}