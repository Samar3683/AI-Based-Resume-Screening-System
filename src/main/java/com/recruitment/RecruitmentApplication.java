package com.recruitment;

import com.recruitment.business.interfaces.*;
import com.recruitment.business.services.*;
import com.recruitment.config.DatabaseConfig;
import com.recruitment.dal.dao.*;
import com.recruitment.dal.implementations.*;
import com.recruitment.facade.RecruitmentFacade;
import com.recruitment.facade.RecruitmentFacadeImpl;
import com.recruitment.ui.ConsoleUI;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

/**
 * Main application entry point for AI-Based Resume Screening System
 * Follows enterprise-level initialization patterns with dependency injection
 */
public class RecruitmentApplication {
    private static final Logger logger = LoggerUtil.getLogger(RecruitmentApplication.class);
    private static RecruitmentFacade recruitmentFacade;

    public static void main(String[] args) {
        try {
            System.out.println("Starting AI-Based Resume Screening System...");
            System.out.println("Please ensure WAMP server is running with MySQL on localhost:3306");
            System.out.println();
            
            // Initialize database configuration
            logger.info("Initializing database...");
            DatabaseConfig.initializeDatabase();
            
            // Initialize application components
            logger.info("Initializing application components...");
            initializeComponents();
            
            // Launch console UI
            logger.info("Starting console interface...");
            ConsoleUI consoleUI = new ConsoleUI(recruitmentFacade);
            consoleUI.start();
            
        } catch (Exception e) {
            logger.error("Critical startup failure", e);
            System.err.println("Critical startup failure: " + e.getMessage());
            System.err.println("Please check:");
            System.err.println("1. WAMP server is running");
            System.err.println("2. MySQL service is started");
            System.err.println("3. Database credentials are correct");
            System.exit(1);
        }
    }

    /**
     * Initialize all application components with proper dependency injection
     */
    private static void initializeComponents() {
        try {
            // Initialize DAOs
            UserDAO userDAO = new UserDAOImpl();
            CandidateDAO candidateDAO = new CandidateDAOImpl();
            JobPostDAO jobPostDAO = new JobPostDAOImpl();
            InterviewDAO interviewDAO = new InterviewDAOImpl();
            ResumeDAO resumeDAO = new ResumeDAOImpl();
            
            // Initialize Services
            AuthenticationService authenticationService = new AuthenticationServiceImpl(userDAO);
            CandidateService candidateService = new CandidateServiceImpl(candidateDAO);
            JobService jobService = new JobServiceImpl(jobPostDAO);
            InterviewService interviewService = new InterviewServiceImpl(interviewDAO, candidateDAO, jobPostDAO);
            ResumeService resumeService = new ResumeServiceImpl(resumeDAO, candidateDAO);
            
            // Initialize Facade
            recruitmentFacade = new RecruitmentFacadeImpl(
                authenticationService,
                candidateService,
                jobService,
                interviewService,
                resumeService
            );
            
            logger.info("All application components initialized successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize application components", e);
            throw new RuntimeException("Component initialization failed", e);
        }
    }

    /**
     * Get the main facade instance
     * @return RecruitmentFacade instance
     */
    public static RecruitmentFacade getRecruitmentFacade() {
        return recruitmentFacade;
    }
}