-- AI-Based Resume Screening System Database Setup
-- Run this script in phpMyAdmin or MySQL Workbench if automatic setup fails

-- Create database
CREATE DATABASE IF NOT EXISTS recruitment_db;
USE recruitment_db;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN DEFAULT TRUE,
    INDEX idx_username (username),
    INDEX idx_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create candidates table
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create job_posts table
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create interviews table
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create resumes table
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create skills table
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert sample users (password: admin123 and hr123)
INSERT IGNORE INTO users (username, password_hash, role) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci/AB2tqC/ho/Ly6wkqeUVlMbMkqjm', 'ADMIN'),
('hr_manager', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Ci/AB2tqC/ho/Ly6wkqeUVlMbMkqjm', 'HR');

-- Insert sample candidates
INSERT IGNORE INTO candidates (full_name, email, phone, education, years_experience, current_position, skills, location) VALUES 
('John Doe', 'john.doe@email.com', '+1234567890', 'BS Computer Science', 5, 'Senior Developer', 'Java, Spring, MySQL, React', 'New York'),
('Jane Smith', 'jane.smith@email.com', '+1234567891', 'MS Software Engineering', 3, 'Full Stack Developer', 'Python, Django, PostgreSQL, Vue.js', 'California'),
('Mike Johnson', 'mike.johnson@email.com', '+1234567892', 'BS Information Technology', 7, 'Tech Lead', 'Java, Microservices, AWS, Docker', 'Texas');

-- Insert sample job posts
INSERT IGNORE INTO job_posts (title, description, department, required_skills, minimum_experience, location, employment_type, salary_range, posted_by) VALUES 
('Senior Java Developer', 'Looking for experienced Java developer with Spring framework knowledge', 'Engineering', 'Java, Spring, MySQL, REST APIs', 4, 'New York', 'FULL_TIME', '$80,000 - $120,000', 1),
('Full Stack Developer', 'Full stack developer position for web application development', 'Engineering', 'JavaScript, React, Node.js, MongoDB', 2, 'California', 'FULL_TIME', '$70,000 - $100,000', 1),
('DevOps Engineer', 'DevOps engineer for cloud infrastructure management', 'Operations', 'AWS, Docker, Kubernetes, Jenkins', 3, 'Remote', 'FULL_TIME', '$90,000 - $130,000', 1);

-- Insert sample skills
INSERT IGNORE INTO skills (skill_name, category, description) VALUES 
('Java', 'Programming Language', 'Object-oriented programming language'),
('Spring', 'Framework', 'Java application framework'),
('MySQL', 'Database', 'Relational database management system'),
('React', 'Frontend Framework', 'JavaScript library for building user interfaces'),
('AWS', 'Cloud Platform', 'Amazon Web Services cloud computing platform'),
('Docker', 'Containerization', 'Platform for developing, shipping, and running applications');

-- Show completion message
SELECT 'Database setup completed successfully!' as Status;