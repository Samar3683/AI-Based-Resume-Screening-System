package com.recruitment.ui;

import com.recruitment.dto.*;
import com.recruitment.dto.builders.CandidateBuilder;
import com.recruitment.dto.builders.JobBuilder;
import com.recruitment.facade.RecruitmentFacade;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.util.List;
import java.util.Scanner;

/**
 * Simple Console-based User Interface for testing the application
 * Demonstrates all major functionality of the recruitment system
 */
public class ConsoleUI {
    private static final Logger logger = LoggerUtil.getLogger(ConsoleUI.class);
    private final RecruitmentFacade recruitmentFacade;
    private final Scanner scanner;
    private UserDTO currentUser;

    public ConsoleUI(RecruitmentFacade recruitmentFacade) {
        this.recruitmentFacade = recruitmentFacade;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=================================================");
        System.out.println("    AI-Based Resume Screening System");
        System.out.println("=================================================");
        System.out.println();

        // Login first
        if (login()) {
            showMainMenu();
        } else {
            System.out.println("Login failed. Exiting...");
        }
    }

    private boolean login() {
        System.out.println("LOGIN");
        System.out.println("-----");
        System.out.print("Username (try 'admin' or 'hr_manager'): ");
        String username = scanner.nextLine();
        System.out.print("Password (try 'admin123' or 'hr123'): ");
        String password = scanner.nextLine();

        currentUser = recruitmentFacade.login(username, password);
        if (currentUser != null) {
            System.out.println("Login successful! Welcome, " + currentUser.getUsername());
            System.out.println("Role: " + currentUser.getRole());
            System.out.println();
            return true;
        } else {
            System.out.println("Invalid credentials!");
            return false;
        }
    }

    private void showMainMenu() {
        while (true) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Candidate Management");
            System.out.println("2. Job Management");
            System.out.println("3. Interview Management");
            System.out.println("4. Ranking & Matching");
            System.out.println("5. Reports");
            System.out.println("6. Dashboard Analytics");
            System.out.println("0. Logout & Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1" -> candidateMenu();
                case "2" -> jobMenu();
                case "3" -> interviewMenu();
                case "4" -> rankingMenu();
                case "5" -> reportsMenu();
                case "6" -> showDashboard();
                case "0" -> {
                    logout();
                    return;
                }
                default -> System.out.println("Invalid option!");
            }
        }
    }

    private void candidateMenu() {
        System.out.println("\n=== CANDIDATE MANAGEMENT ===");
        System.out.println("1. View All Candidates");
        System.out.println("2. Search Candidates");
        System.out.println("3. Add New Candidate");
        System.out.println("4. View Candidate Details");
        System.out.println("0. Back to Main Menu");
        System.out.print("Choose option: ");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1" -> viewAllCandidates();
            case "2" -> searchCandidates();
            case "3" -> addCandidate();
            case "4" -> viewCandidateDetails();
            case "0" -> { /* Return to main menu */ }
            default -> System.out.println("Invalid option!");
        }
    }

    private void viewAllCandidates() {
        System.out.println("\n=== ALL CANDIDATES ===");
        List<CandidateDTO> candidates = recruitmentFacade.getAllCandidates();
        if (candidates.isEmpty()) {
            System.out.println("No candidates found.");
        } else {
            System.out.printf("%-5s %-20s %-25s %-15s %-10s%n", "ID", "Name", "Email", "Position", "Experience");
            System.out.println("--------------------------------------------------------------------------------");
            for (CandidateDTO candidate : candidates) {
                System.out.printf("%-5d %-20s %-25s %-15s %-10s%n",
                    candidate.getId(),
                    candidate.getFullName(),
                    candidate.getEmail(),
                    candidate.getCurrentPosition() != null ? candidate.getCurrentPosition() : "N/A",
                    candidate.getYearsExperience() != null ? candidate.getYearsExperience() + " years" : "N/A"
                );
            }
        }
    }

    private void searchCandidates() {
        System.out.print("Enter search term: ");
        String searchTerm = scanner.nextLine();
        List<CandidateDTO> candidates = recruitmentFacade.searchCandidates(searchTerm);
        
        System.out.println("\n=== SEARCH RESULTS ===");
        if (candidates.isEmpty()) {
            System.out.println("No candidates found matching: " + searchTerm);
        } else {
            System.out.printf("%-5s %-20s %-25s %-15s%n", "ID", "Name", "Email", "Position");
            System.out.println("---------------------------------------------------------------");
            for (CandidateDTO candidate : candidates) {
                System.out.printf("%-5d %-20s %-25s %-15s%n",
                    candidate.getId(),
                    candidate.getFullName(),
                    candidate.getEmail(),
                    candidate.getCurrentPosition() != null ? candidate.getCurrentPosition() : "N/A"
                );
            }
        }
    }

    private void addCandidate() {
        System.out.println("\n=== ADD NEW CANDIDATE ===");
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();
        System.out.print("Education: ");
        String education = scanner.nextLine();
        System.out.print("Years of Experience: ");
        Integer experience = null;
        try {
            experience = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid experience value, setting to 0");
            experience = 0;
        }
        System.out.print("Current Position: ");
        String position = scanner.nextLine();
        System.out.print("Skills (comma-separated): ");
        String skills = scanner.nextLine();
        System.out.print("Location: ");
        String location = scanner.nextLine();

        CandidateBuilder candidateBuilder = new CandidateBuilder()
                .setFullName(fullName)
                .setEmail(email)
                .setPhone(phone)
                .setEducation(education)
                .setYearsExperience(experience)
                .setCurrentPosition(position)
                .setSkills(skills)
                .setLocation(location);

        CandidateDTO created = recruitmentFacade.createCandidate(candidateBuilder.build());
        if (created != null) {
            System.out.println("Candidate created successfully with ID: " + created.getId());
        } else {
            System.out.println("Failed to create candidate.");
        }
    }

    private void viewCandidateDetails() {
        System.out.print("Enter Candidate ID: ");
        try {
            Long candidateId = Long.parseLong(scanner.nextLine());
            CandidateDTO candidate = recruitmentFacade.getCandidateById(candidateId);
            if (candidate != null) {
                System.out.println("\n=== CANDIDATE DETAILS ===");
                System.out.println("ID: " + candidate.getId());
                System.out.println("Name: " + candidate.getFullName());
                System.out.println("Email: " + candidate.getEmail());
                System.out.println("Phone: " + candidate.getPhone());
                System.out.println("Education: " + candidate.getEducation());
                System.out.println("Experience: " + candidate.getYearsExperience() + " years");
                System.out.println("Position: " + candidate.getCurrentPosition());
                System.out.println("Skills: " + candidate.getSkills());
                System.out.println("Location: " + candidate.getLocation());
            } else {
                System.out.println("Candidate not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid candidate ID.");
        }
    }

    private void jobMenu() {
        System.out.println("\n=== JOB MANAGEMENT ===");
        System.out.println("1. View All Active Jobs");
        System.out.println("2. Add New Job");
        System.out.println("3. View Job Details");
        System.out.println("0. Back to Main Menu");
        System.out.print("Choose option: ");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1" -> viewAllJobs();
            case "2" -> addJob();
            case "3" -> viewJobDetails();
            case "0" -> { /* Return to main menu */ }
            default -> System.out.println("Invalid option!");
        }
    }

    private void viewAllJobs() {
        System.out.println("\n=== ALL ACTIVE JOBS ===");
        List<JobDTO> jobs = recruitmentFacade.getAllActiveJobs();
        if (jobs.isEmpty()) {
            System.out.println("No active jobs found.");
        } else {
            System.out.printf("%-5s %-25s %-15s %-15s %-10s%n", "ID", "Title", "Department", "Location", "Min Exp");
            System.out.println("--------------------------------------------------------------------------------");
            for (JobDTO job : jobs) {
                System.out.printf("%-5d %-25s %-15s %-15s %-10s%n",
                    job.getId(),
                    job.getTitle(),
                    job.getDepartment(),
                    job.getLocation() != null ? job.getLocation() : "N/A",
                    job.getMinimumExperience() != null ? job.getMinimumExperience() + " years" : "N/A"
                );
            }
        }
    }

    private void addJob() {
        System.out.println("\n=== ADD NEW JOB ===");
        System.out.print("Job Title: ");
        String title = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        System.out.print("Department: ");
        String department = scanner.nextLine();
        System.out.print("Required Skills: ");
        String skills = scanner.nextLine();
        System.out.print("Minimum Experience (years): ");
        Integer minExp = null;
        try {
            minExp = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            minExp = 0;
        }
        System.out.print("Location: ");
        String location = scanner.nextLine();
        System.out.print("Employment Type (FULL_TIME/PART_TIME/CONTRACT): ");
        String empType = scanner.nextLine();
        System.out.print("Salary Range: ");
        String salary = scanner.nextLine();

        JobBuilder jobBuilder = new JobBuilder()
                .setTitle(title)
                .setDescription(description)
                .setDepartment(department)
                .setRequiredSkills(skills)
                .setMinimumExperience(minExp)
                .setLocation(location)
                .setEmploymentType(empType)
                .setSalaryRange(salary)
                .setPostedBy(currentUser.getId());

        JobDTO created = recruitmentFacade.createJob(jobBuilder.build());
        if (created != null) {
            System.out.println("Job created successfully with ID: " + created.getId());
        } else {
            System.out.println("Failed to create job.");
        }
    }

    private void viewJobDetails() {
        System.out.print("Enter Job ID: ");
        try {
            Long jobId = Long.parseLong(scanner.nextLine());
            JobDTO job = recruitmentFacade.getJobById(jobId);
            if (job != null) {
                System.out.println("\n=== JOB DETAILS ===");
                System.out.println("ID: " + job.getId());
                System.out.println("Title: " + job.getTitle());
                System.out.println("Department: " + job.getDepartment());
                System.out.println("Description: " + job.getDescription());
                System.out.println("Required Skills: " + job.getRequiredSkills());
                System.out.println("Min Experience: " + job.getMinimumExperience() + " years");
                System.out.println("Location: " + job.getLocation());
                System.out.println("Employment Type: " + job.getEmploymentType());
                System.out.println("Salary Range: " + job.getSalaryRange());
            } else {
                System.out.println("Job not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid job ID.");
        }
    }

    private void interviewMenu() {
        System.out.println("\n=== INTERVIEW MANAGEMENT ===");
        System.out.println("1. Schedule Interview");
        System.out.println("2. View Interviews for Candidate");
        System.out.println("3. View Interviews for Job");
        System.out.println("0. Back to Main Menu");
        System.out.print("Choose option: ");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1" -> scheduleInterview();
            case "2" -> viewCandidateInterviews();
            case "3" -> viewJobInterviews();
            case "0" -> { /* Return to main menu */ }
            default -> System.out.println("Invalid option!");
        }
    }

    private void scheduleInterview() {
        System.out.println("\n=== SCHEDULE INTERVIEW ===");
        System.out.print("Candidate ID: ");
        try {
            Long candidateId = Long.parseLong(scanner.nextLine());
            System.out.print("Job ID: ");
            Long jobId = Long.parseLong(scanner.nextLine());
            System.out.print("Date & Time (YYYY-MM-DD HH:MM): ");
            String dateTime = scanner.nextLine();
            System.out.print("Interview Type (PHONE/VIDEO/IN_PERSON): ");
            String type = scanner.nextLine();

            InterviewDTO interview = recruitmentFacade.scheduleInterview(candidateId, jobId, dateTime, type);
            if (interview != null) {
                System.out.println("Interview scheduled successfully with ID: " + interview.getId());
            } else {
                System.out.println("Failed to schedule interview.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.");
        }
    }

    private void viewCandidateInterviews() {
        System.out.print("Enter Candidate ID: ");
        try {
            Long candidateId = Long.parseLong(scanner.nextLine());
            List<InterviewDTO> interviews = recruitmentFacade.getInterviewsForCandidate(candidateId);
            
            System.out.println("\n=== CANDIDATE INTERVIEWS ===");
            if (interviews.isEmpty()) {
                System.out.println("No interviews found for this candidate.");
            } else {
                System.out.printf("%-5s %-20s %-15s %-15s %-10s%n", "ID", "Job Title", "Date & Time", "Type", "Status");
                System.out.println("------------------------------------------------------------------------");
                for (InterviewDTO interview : interviews) {
                    System.out.printf("%-5d %-20s %-15s %-15s %-10s%n",
                        interview.getId(),
                        interview.getJobTitle(),
                        interview.getScheduledDateTime().toString().substring(0, 16),
                        interview.getInterviewType(),
                        interview.getStatus()
                    );
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid candidate ID.");
        }
    }

    private void viewJobInterviews() {
        System.out.print("Enter Job ID: ");
        try {
            Long jobId = Long.parseLong(scanner.nextLine());
            List<InterviewDTO> interviews = recruitmentFacade.getInterviewsForJob(jobId);
            
            System.out.println("\n=== JOB INTERVIEWS ===");
            if (interviews.isEmpty()) {
                System.out.println("No interviews found for this job.");
            } else {
                System.out.printf("%-5s %-20s %-15s %-15s %-10s%n", "ID", "Candidate Name", "Date & Time", "Type", "Status");
                System.out.println("------------------------------------------------------------------------");
                for (InterviewDTO interview : interviews) {
                    System.out.printf("%-5d %-20s %-15s %-15s %-10s%n",
                        interview.getId(),
                        interview.getCandidateName(),
                        interview.getScheduledDateTime().toString().substring(0, 16),
                        interview.getInterviewType(),
                        interview.getStatus()
                    );
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid job ID.");
        }
    }

    private void rankingMenu() {
        System.out.println("\n=== RANKING & MATCHING ===");
        System.out.println("1. Rank Candidates for Job");
        System.out.println("2. Find Matching Candidates");
        System.out.println("0. Back to Main Menu");
        System.out.print("Choose option: ");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1" -> rankCandidates();
            case "2" -> findMatches();
            case "0" -> { /* Return to main menu */ }
            default -> System.out.println("Invalid option!");
        }
    }

    private void rankCandidates() {
        System.out.print("Enter Job ID: ");
        try {
            Long jobId = Long.parseLong(scanner.nextLine());
            System.out.print("Ranking Strategy (SKILL_BASED/EXPERIENCE_BASED): ");
            String strategy = scanner.nextLine();

            List<RankingDTO> rankings = recruitmentFacade.rankCandidatesForJob(jobId, strategy);
            
            System.out.println("\n=== CANDIDATE RANKINGS ===");
            if (rankings.isEmpty()) {
                System.out.println("No candidates found for ranking.");
            } else {
                System.out.printf("%-5s %-20s %-15s %-10s%n", "Rank", "Candidate Name", "Strategy", "Score");
                System.out.println("--------------------------------------------------------");
                int rank = 1;
                for (RankingDTO ranking : rankings) {
                    System.out.printf("%-5d %-20s %-15s %-10.2f%n",
                        rank++,
                        ranking.getCandidateName(),
                        ranking.getStrategy(),
                        ranking.getScore()
                    );
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid job ID.");
        }
    }

    private void findMatches() {
        System.out.print("Enter Job ID: ");
        try {
            Long jobId = Long.parseLong(scanner.nextLine());
            System.out.print("Minimum Score (0-100): ");
            double minScore = Double.parseDouble(scanner.nextLine());

            List<RankingDTO> matches = recruitmentFacade.findMatchingCandidates(jobId, minScore);
            
            System.out.println("\n=== MATCHING CANDIDATES ===");
            if (matches.isEmpty()) {
                System.out.println("No candidates found matching the criteria.");
            } else {
                System.out.printf("%-20s %-10s%n", "Candidate Name", "Score");
                System.out.println("--------------------------------");
                for (RankingDTO match : matches) {
                    System.out.printf("%-20s %-10.2f%n",
                        match.getCandidateName(),
                        match.getScore()
                    );
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input format.");
        }
    }

    private void reportsMenu() {
        System.out.println("\n=== REPORTS ===");
        System.out.println("1. Generate Ranking Report");
        System.out.println("2. Generate Candidate Report");
        System.out.println("0. Back to Main Menu");
        System.out.print("Choose option: ");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1" -> generateRankingReport();
            case "2" -> generateCandidateReport();
            case "0" -> { /* Return to main menu */ }
            default -> System.out.println("Invalid option!");
        }
    }

    private void generateRankingReport() {
        System.out.print("Enter Job ID: ");
        try {
            Long jobId = Long.parseLong(scanner.nextLine());
            String report = recruitmentFacade.generateRankingReport(jobId);
            System.out.println("\n" + report);
        } catch (NumberFormatException e) {
            System.out.println("Invalid job ID.");
        }
    }

    private void generateCandidateReport() {
        System.out.print("Enter Candidate ID: ");
        try {
            Long candidateId = Long.parseLong(scanner.nextLine());
            String report = recruitmentFacade.generateCandidateReport(candidateId);
            System.out.println("\n" + report);
        } catch (NumberFormatException e) {
            System.out.println("Invalid candidate ID.");
        }
    }

    private void showDashboard() {
        System.out.println("\n=== DASHBOARD ANALYTICS ===");
        DashboardDTO dashboard = recruitmentFacade.getDashboardAnalytics();
        
        System.out.println("OVERVIEW:");
        System.out.println("- Total Candidates: " + dashboard.getTotalCandidates());
        System.out.println("- Active Jobs: " + dashboard.getTotalActiveJobs());
        System.out.println("- Total Interviews: " + dashboard.getTotalInterviews());
        System.out.println("- Pending Interviews: " + dashboard.getPendingInterviews());
        System.out.println("- Completed Interviews: " + dashboard.getCompletedInterviews());
        System.out.println("- New Candidates This Month: " + dashboard.getNewCandidatesThisMonth());
        System.out.println("- New Jobs This Month: " + dashboard.getNewJobsThisMonth());
        System.out.printf("- Average Candidate Score: %.2f%n", dashboard.getAverageCandidateScore());
        
        System.out.println("\nTOP JOBS:");
        for (DashboardDTO.JobSummaryDTO job : dashboard.getTopJobs()) {
            System.out.printf("- %s (%d applicants, avg score: %.1f)%n", 
                job.getTitle(), job.getCandidateCount(), job.getAverageScore());
        }
        
        System.out.println("\nTOP CANDIDATES:");
        for (DashboardDTO.CandidateRankingDTO candidate : dashboard.getTopCandidates()) {
            System.out.printf("- %s (%s, score: %.1f)%n", 
                candidate.getName(), candidate.getCurrentPosition(), candidate.getAverageScore());
        }
    }

    private void logout() {
        if (currentUser != null) {
            recruitmentFacade.logout(currentUser.getId());
            System.out.println("Logged out successfully. Goodbye!");
        }
    }
}