package com.recruitment.facade;

import com.recruitment.business.interfaces.*;
import com.recruitment.business.strategies.RankingStrategy;
import com.recruitment.business.strategies.ExperienceBasedRankingStrategy;
import com.recruitment.business.strategies.SkillBasedRankingStrategy;
import com.recruitment.constants.ApplicationConstants;
import com.recruitment.dto.*;
import com.recruitment.factory.PDFParserFactory;
import com.recruitment.factory.DOCXParserFactory;
import com.recruitment.factory.parsers.ResumeParser;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Recruitment Facade Implementation
 * Coordinates all business services and provides unified interface to presentation layer
 */
public class RecruitmentFacadeImpl implements RecruitmentFacade {
    private static final Logger logger = LoggerUtil.getLogger(RecruitmentFacadeImpl.class);
    
    private final AuthenticationService authenticationService;
    private final CandidateService candidateService;
    private final JobService jobService;
    private final InterviewService interviewService;
    private final ResumeService resumeService;
    private final Map<String, RankingStrategy> rankingStrategies;

    public RecruitmentFacadeImpl(AuthenticationService authenticationService,
                                CandidateService candidateService,
                                JobService jobService,
                                InterviewService interviewService,
                                ResumeService resumeService) {
        this.authenticationService = authenticationService;
        this.candidateService = candidateService;
        this.jobService = jobService;
        this.interviewService = interviewService;
        this.resumeService = resumeService;
        
        // Initialize ranking strategies
        this.rankingStrategies = new HashMap<>();
        this.rankingStrategies.put("EXPERIENCE_BASED", new ExperienceBasedRankingStrategy());
        this.rankingStrategies.put("SKILL_BASED", new SkillBasedRankingStrategy());
    }

    // Authentication Operations
    @Override
    public UserDTO login(String username, String password) {
        try {
            logger.info("Login attempt for username: {}", username);
            UserDTO user = authenticationService.authenticate(username, password);
            
            if (user != null) {
                logger.info("Login successful for user: {}", username);
            } else {
                logger.warn("Login failed for user: {}", username);
            }
            
            return user;
        } catch (Exception e) {
            logger.error("Error during login for user: {}", username, e);
            return null;
        }
    }

    @Override
    public void logout(Long userId) {
        try {
            authenticationService.logout(userId);
            logger.info("User logged out: {}", userId);
        } catch (Exception e) {
            logger.error("Error during logout for user: {}", userId, e);
        }
    }

    @Override
    public UserDTO createUser(String username, String password, String role) {
        try {
            logger.info("Creating new user: {} with role: {}", username, role);
            return authenticationService.createUser(username, password, role);
        } catch (Exception e) {
            logger.error("Error creating user: {}", username, e);
            return null;
        }
    }

    @Override
    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        try {
            return authenticationService.changePassword(userId, currentPassword, newPassword);
        } catch (Exception e) {
            logger.error("Error changing password for user: {}", userId, e);
            return false;
        }
    }

    // Candidate Management
    @Override
    public CandidateDTO createCandidate(CandidateDTO candidateDTO) {
        try {
            logger.info("Creating new candidate: {}", candidateDTO.getEmail());
            return candidateService.createCandidate(candidateDTO);
        } catch (Exception e) {
            logger.error("Error creating candidate: {}", candidateDTO.getEmail(), e);
            return null;
        }
    }

    @Override
    public CandidateDTO updateCandidate(CandidateDTO candidateDTO) {
        try {
            logger.info("Updating candidate: {}", candidateDTO.getId());
            return candidateService.updateCandidate(candidateDTO);
        } catch (Exception e) {
            logger.error("Error updating candidate: {}", candidateDTO.getId(), e);
            return null;
        }
    }

    @Override
    public CandidateDTO getCandidateById(Long candidateId) {
        try {
            return candidateService.getCandidateById(candidateId);
        } catch (Exception e) {
            logger.error("Error getting candidate by ID: {}", candidateId, e);
            return null;
        }
    }

    @Override
    public List<CandidateDTO> getAllCandidates() {
        try {
            return candidateService.getAllCandidates();
        } catch (Exception e) {
            logger.error("Error getting all candidates", e);
            return List.of();
        }
    }

    @Override
    public List<CandidateDTO> searchCandidates(String searchTerm) {
        try {
            return candidateService.searchCandidates(searchTerm);
        } catch (Exception e) {
            logger.error("Error searching candidates with term: {}", searchTerm, e);
            return List.of();
        }
    }

    @Override
    public boolean deleteCandidate(Long candidateId) {
        try {
            return candidateService.deleteCandidate(candidateId);
        } catch (Exception e) {
            logger.error("Error deleting candidate: {}", candidateId, e);
            return false;
        }
    }

    // Resume Processing
    @Override
    public boolean uploadResume(Long candidateId, String filePath, String fileName) {
        try {
            logger.info("Uploading resume for candidate: {} - {}", candidateId, fileName);
            
            // Extract text from resume
            String extractedText = extractResumeText(filePath);
            if (extractedText == null || extractedText.trim().isEmpty()) {
                logger.warn("No text extracted from resume: {}", fileName);
                return false;
            }
            
            // Save resume information
            return resumeService.saveResume(candidateId, fileName, filePath, extractedText);
            
        } catch (Exception e) {
            logger.error("Error uploading resume for candidate: {}", candidateId, e);
            return false;
        }
    }

    @Override
    public String extractResumeText(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                logger.warn("Resume file not found: {}", filePath);
                return null;
            }
            
            ResumeParser parser = getParserForFile(file);
            if (parser == null) {
                logger.warn("No parser available for file: {}", filePath);
                return null;
            }
            
            return parser.parseResume(file);
            
        } catch (Exception e) {
            logger.error("Error extracting text from resume: {}", filePath, e);
            return null;
        }
    }

    /**
     * Get appropriate parser for file
     */
    private ResumeParser getParserForFile(File file) {
        String fileName = file.getName().toLowerCase();
        
        if (fileName.endsWith(".pdf")) {
            PDFParserFactory factory = new PDFParserFactory();
            return factory.createParser();
        } else if (fileName.endsWith(".docx")) {
            DOCXParserFactory factory = new DOCXParserFactory();
            return factory.createParser();
        }
        
        return null;
    }

    @Override
    public List<String> extractSkills(String resumeText) {
        try {
            if (resumeText == null || resumeText.trim().isEmpty()) {
                return List.of();
            }
            
            // Simple skill extraction - in a real system this would be more sophisticated
            String[] commonSkills = {
                "java", "python", "javascript", "c++", "c#", "sql", "mysql", "postgresql",
                "spring", "hibernate", "react", "angular", "vue", "node.js", "express",
                "docker", "kubernetes", "aws", "azure", "gcp", "jenkins", "git", "maven",
                "gradle", "junit", "selenium", "rest", "soap", "microservices", "agile",
                "scrum", "html", "css", "bootstrap", "jquery", "mongodb", "redis",
                "elasticsearch", "kafka", "rabbitmq", "linux", "windows", "macos"
            };
            
            String resumeLower = resumeText.toLowerCase();
            return Arrays.stream(commonSkills)
                    .filter(skill -> resumeLower.contains(skill))
                    .collect(Collectors.toList());
                    
        } catch (Exception e) {
            logger.error("Error extracting skills from resume text", e);
            return List.of();
        }
    }

    // Job Management
    @Override
    public JobDTO createJob(JobDTO jobDTO) {
        try {
            logger.info("Creating new job: {}", jobDTO.getTitle());
            return jobService.createJob(jobDTO);
        } catch (Exception e) {
            logger.error("Error creating job: {}", jobDTO.getTitle(), e);
            return null;
        }
    }

    @Override
    public JobDTO updateJob(JobDTO jobDTO) {
        try {
            logger.info("Updating job: {}", jobDTO.getId());
            return jobService.updateJob(jobDTO);
        } catch (Exception e) {
            logger.error("Error updating job: {}", jobDTO.getId(), e);
            return null;
        }
    }

    @Override
    public JobDTO getJobById(Long jobId) {
        try {
            return jobService.getJobById(jobId);
        } catch (Exception e) {
            logger.error("Error getting job by ID: {}", jobId, e);
            return null;
        }
    }

    @Override
    public List<JobDTO> getAllActiveJobs() {
        try {
            return jobService.getAllActiveJobs();
        } catch (Exception e) {
            logger.error("Error getting all active jobs", e);
            return List.of();
        }
    }

    @Override
    public boolean deleteJob(Long jobId) {
        try {
            return jobService.deleteJob(jobId);
        } catch (Exception e) {
            logger.error("Error deleting job: {}", jobId, e);
            return false;
        }
    }

    // Ranking and Matching
    @Override
    public List<RankingDTO> rankCandidatesForJob(Long jobId, String strategy) {
        try {
            logger.info("Ranking candidates for job: {} using strategy: {}", jobId, strategy);
            
            JobDTO job = jobService.getJobById(jobId);
            if (job == null) {
                logger.warn("Job not found for ranking: {}", jobId);
                return List.of();
            }
            
            List<CandidateDTO> candidates = candidateService.getAllCandidates();
            RankingStrategy rankingStrategy = rankingStrategies.get(strategy.toUpperCase());
            
            if (rankingStrategy == null) {
                logger.warn("Unknown ranking strategy: {}", strategy);
                rankingStrategy = rankingStrategies.get("SKILL_BASED"); // Default
            }
            
            List<RankingDTO> rankings = new ArrayList<>();
            
            for (CandidateDTO candidate : candidates) {
                double score = rankingStrategy.calculateScore(candidate, job);
                RankingDTO ranking = new RankingDTO(
                    null, // ID will be set if saved to database
                    candidate.getId(),
                    jobId,
                    candidate.getFullName(),
                    job.getTitle(),
                    score,
                    rankingStrategy.getStrategyName(),
                    LocalDateTime.now()
                );
                rankings.add(ranking);
            }
            
            // Sort by score descending
            rankings.sort((r1, r2) -> Double.compare(r2.getScore(), r1.getScore()));
            
            return rankings;
            
        } catch (Exception e) {
            logger.error("Error ranking candidates for job: {}", jobId, e);
            return List.of();
        }
    }

    @Override
    public List<RankingDTO> findMatchingCandidates(Long jobId, double minScore) {
        try {
            List<RankingDTO> allRankings = rankCandidatesForJob(jobId, "SKILL_BASED");
            return allRankings.stream()
                    .filter(ranking -> ranking.getScore() >= minScore)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error finding matching candidates for job: {}", jobId, e);
            return List.of();
        }
    }

    // Interview Management
    @Override
    public InterviewDTO scheduleInterview(Long candidateId, Long jobId, String dateTime, String type) {
        try {
            logger.info("Scheduling interview for candidate: {} and job: {}", candidateId, jobId);
            return interviewService.scheduleInterview(candidateId, jobId, dateTime, type);
        } catch (Exception e) {
            logger.error("Error scheduling interview for candidate: {} and job: {}", candidateId, jobId, e);
            return null;
        }
    }

    @Override
    public List<InterviewDTO> getInterviewsForCandidate(Long candidateId) {
        try {
            return interviewService.getInterviewsForCandidate(candidateId);
        } catch (Exception e) {
            logger.error("Error getting interviews for candidate: {}", candidateId, e);
            return List.of();
        }
    }

    @Override
    public List<InterviewDTO> getInterviewsForJob(Long jobId) {
        try {
            return interviewService.getInterviewsForJob(jobId);
        } catch (Exception e) {
            logger.error("Error getting interviews for job: {}", jobId, e);
            return List.of();
        }
    }

    @Override
    public boolean updateInterviewStatus(Long interviewId, String status) {
        try {
            return interviewService.updateInterviewStatus(interviewId, status);
        } catch (Exception e) {
            logger.error("Error updating interview status: {}", interviewId, e);
            return false;
        }
    }

    // Reporting
    @Override
    public String generateRankingReport(Long jobId) {
        try {
            logger.info("Generating ranking report for job: {}", jobId);
            
            JobDTO job = jobService.getJobById(jobId);
            if (job == null) {
                return "Job not found";
            }
            
            List<RankingDTO> rankings = rankCandidatesForJob(jobId, "SKILL_BASED");
            
            StringBuilder report = new StringBuilder();
            report.append("CANDIDATE RANKING REPORT\n");
            report.append("========================\n\n");
            report.append("Job: ").append(job.getTitle()).append("\n");
            report.append("Department: ").append(job.getDepartment()).append("\n");
            report.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
            
            report.append("CANDIDATE RANKINGS:\n");
            report.append("-------------------\n");
            
            int rank = 1;
            for (RankingDTO ranking : rankings) {
                report.append(String.format("%d. %s - Score: %.2f%%\n", 
                    rank++, ranking.getCandidateName(), ranking.getScore()));
            }
            
            return report.toString();
            
        } catch (Exception e) {
            logger.error("Error generating ranking report for job: {}", jobId, e);
            return "Error generating report: " + e.getMessage();
        }
    }

    @Override
    public String generateCandidateReport(Long candidateId) {
        try {
            logger.info("Generating candidate report for: {}", candidateId);
            
            CandidateDTO candidate = candidateService.getCandidateById(candidateId);
            if (candidate == null) {
                return "Candidate not found";
            }
            
            List<InterviewDTO> interviews = interviewService.getInterviewsForCandidate(candidateId);
            
            StringBuilder report = new StringBuilder();
            report.append("CANDIDATE PROFILE REPORT\n");
            report.append("========================\n\n");
            report.append("Name: ").append(candidate.getFullName()).append("\n");
            report.append("Email: ").append(candidate.getEmail()).append("\n");
            report.append("Phone: ").append(candidate.getPhone()).append("\n");
            report.append("Experience: ").append(candidate.getYearsExperience()).append(" years\n");
            report.append("Current Position: ").append(candidate.getCurrentPosition()).append("\n");
            report.append("Education: ").append(candidate.getEducation()).append("\n");
            report.append("Location: ").append(candidate.getLocation()).append("\n\n");
            
            report.append("SKILLS:\n");
            report.append("-------\n");
            report.append(candidate.getSkills()).append("\n\n");
            
            report.append("INTERVIEW HISTORY:\n");
            report.append("------------------\n");
            if (interviews.isEmpty()) {
                report.append("No interviews scheduled\n");
            } else {
                for (InterviewDTO interview : interviews) {
                    report.append(String.format("- %s (%s) - %s - Status: %s\n",
                        interview.getJobTitle(),
                        interview.getInterviewType(),
                        interview.getScheduledDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                        interview.getStatus()));
                }
            }
            
            return report.toString();
            
        } catch (Exception e) {
            logger.error("Error generating candidate report for: {}", candidateId, e);
            return "Error generating report: " + e.getMessage();
        }
    }

    @Override
    public DashboardDTO getDashboardAnalytics() {
        try {
            logger.info("Generating dashboard analytics");
            
            List<CandidateDTO> candidates = candidateService.getAllCandidates();
            List<JobDTO> jobs = jobService.getAllActiveJobs();
            List<InterviewDTO> allInterviews = new ArrayList<>();
            
            // Collect all interviews
            for (JobDTO job : jobs) {
                allInterviews.addAll(interviewService.getInterviewsForJob(job.getId()));
            }
            
            // Calculate metrics
            int totalCandidates = candidates.size();
            int totalActiveJobs = jobs.size();
            int totalInterviews = allInterviews.size();
            
            long pendingInterviews = allInterviews.stream()
                    .filter(i -> "SCHEDULED".equals(i.getStatus()))
                    .count();
            
            long completedInterviews = allInterviews.stream()
                    .filter(i -> "COMPLETED".equals(i.getStatus()))
                    .count();
            
            // Calculate monthly metrics (simplified)
            LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
            
            long newCandidatesThisMonth = candidates.stream()
                    .filter(c -> c.getCreatedAt().isAfter(oneMonthAgo))
                    .count();
            
            long newJobsThisMonth = jobs.stream()
                    .filter(j -> j.getCreatedAt().isAfter(oneMonthAgo))
                    .count();
            
            // Calculate average candidate score (simplified)
            double averageCandidateScore = candidates.stream()
                    .mapToInt(c -> c.getYearsExperience() != null ? c.getYearsExperience() * 10 : 50)
                    .average()
                    .orElse(0.0);
            
            // Create summary lists (top 5)
            List<DashboardDTO.JobSummaryDTO> topJobs = jobs.stream()
                    .limit(5)
                    .map(job -> new DashboardDTO.JobSummaryDTO(
                        job.getId(),
                        job.getTitle(),
                        (int) candidates.stream().filter(c -> 
                            c.getSkills() != null && 
                            job.getRequiredSkills() != null &&
                            c.getSkills().toLowerCase().contains(
                                job.getRequiredSkills().toLowerCase().split(",")[0].trim())
                        ).count(),
                        75.0 // Simplified average score
                    ))
                    .collect(Collectors.toList());
            
            List<DashboardDTO.CandidateRankingDTO> topCandidates = candidates.stream()
                    .limit(5)
                    .map(candidate -> new DashboardDTO.CandidateRankingDTO(
                        candidate.getId(),
                        candidate.getFullName(),
                        candidate.getCurrentPosition(),
                        candidate.getYearsExperience() != null ? candidate.getYearsExperience() * 10.0 : 50.0
                    ))
                    .collect(Collectors.toList());
            
            List<DashboardDTO.InterviewSummaryDTO> upcomingInterviews = allInterviews.stream()
                    .filter(i -> "SCHEDULED".equals(i.getStatus()))
                    .filter(i -> i.getScheduledDateTime().isAfter(LocalDateTime.now()))
                    .limit(5)
                    .map(interview -> new DashboardDTO.InterviewSummaryDTO(
                        interview.getId(),
                        interview.getCandidateName(),
                        interview.getJobTitle(),
                        interview.getScheduledDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                        interview.getStatus()
                    ))
                    .collect(Collectors.toList());
            
            return new DashboardDTO(
                totalCandidates,
                totalActiveJobs,
                totalInterviews,
                (int) pendingInterviews,
                (int) completedInterviews,
                (int) newCandidatesThisMonth,
                (int) newJobsThisMonth,
                averageCandidateScore,
                topJobs,
                topCandidates,
                upcomingInterviews
            );
            
        } catch (Exception e) {
            logger.error("Error generating dashboard analytics", e);
            return new DashboardDTO(0, 0, 0, 0, 0, 0, 0, 0.0, List.of(), List.of(), List.of());
        }
    }

    // System Operations
    @Override
    public boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.matches(ApplicationConstants.EMAIL_REGEX);
    }

    @Override
    public boolean validatePassword(String password) {
        return authenticationService.isValidPassword(password);
    }

    @Override
    public List<String> getSupportedFileFormats() {
        return Arrays.asList(ApplicationConstants.SUPPORTED_RESUME_FORMATS);
    }
  
}