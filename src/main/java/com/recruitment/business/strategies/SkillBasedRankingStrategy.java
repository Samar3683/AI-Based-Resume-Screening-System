package com.recruitment.business.strategies;

import com.recruitment.constants.ApplicationConstants;
import com.recruitment.dto.CandidateDTO;
import com.recruitment.dto.JobDTO;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Skill-Based Ranking Strategy
 * Focuses primarily on technical skills matching
 */
public class SkillBasedRankingStrategy implements RankingStrategy {
    private static final Logger logger = LoggerUtil.getLogger(SkillBasedRankingStrategy.class);
    
    private static final double SKILLS_WEIGHT = 0.70;
    private static final double EXPERIENCE_WEIGHT = 0.20;
    private static final double EDUCATION_WEIGHT = 0.10;

    @Override
    public double calculateScore(CandidateDTO candidate, JobDTO job) {
        if (candidate == null || job == null) {
            logger.warn("Null candidate or job provided for ranking");
            return 0.0;
        }

        try {
            double skillsScore = calculateSkillsScore(candidate, job);
            double experienceScore = calculateExperienceScore(candidate, job);
            double educationScore = calculateEducationScore(candidate);

            double totalScore = (skillsScore * SKILLS_WEIGHT) + 
                              (experienceScore * EXPERIENCE_WEIGHT) + 
                              (educationScore * EDUCATION_WEIGHT);

            // Ensure score is within valid range
            return Math.max(ApplicationConstants.MIN_SCORE, 
                          Math.min(ApplicationConstants.MAX_SCORE, totalScore));

        } catch (Exception e) {
            logger.error("Error calculating skill-based score for candidate: {}", 
                        candidate.getId(), e);
            return 0.0;
        }
    }

    @Override
    public String getStrategyName() {
        return "SKILL_BASED";
    }

    @Override
    public String getDescription() {
        return "Prioritizes technical skills matching with 70% weight on skills";
    }

    /**
     * Calculate skills matching score
     * @param candidate Candidate data
     * @param job Job requirements
     * @return Skills score (0-100)
     */
    private double calculateSkillsScore(CandidateDTO candidate, JobDTO job) {
        String requiredSkills = job.getRequiredSkills();
        if (requiredSkills == null || requiredSkills.trim().isEmpty()) {
            return 50.0; // Default score if no skills specified
        }

        // Extract required skills (assuming comma-separated)
        List<String> requiredSkillsList = Arrays.stream(requiredSkills.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        if (requiredSkillsList.isEmpty()) {
            return 50.0;
        }

        // For this implementation, we'll simulate skill extraction
        // In a real system, this would come from resume parsing
        List<String> candidateSkills = extractCandidateSkills(candidate);

        int matchedSkills = 0;
        for (String requiredSkill : requiredSkillsList) {
            if (candidateSkills.contains(requiredSkill.toLowerCase())) {
                matchedSkills++;
            }
        }

        double matchPercentage = (double) matchedSkills / requiredSkillsList.size();
        return matchPercentage * 100.0;
    }

    /**
     * Calculate experience score
     * @param candidate Candidate data
     * @param job Job requirements
     * @return Experience score (0-100)
     */
    private double calculateExperienceScore(CandidateDTO candidate, JobDTO job) {
        Integer candidateExperience = candidate.getYearsExperience();
        Integer requiredExperience = job.getMinimumExperience();

        if (candidateExperience == null) {
            return 0.0;
        }

        if (requiredExperience == null || requiredExperience <= 0) {
            return 100.0; // No experience requirement
        }

        if (candidateExperience >= requiredExperience) {
            // Bonus for extra experience, but capped at 100
            double bonus = Math.min(20.0, (candidateExperience - requiredExperience) * 2.0);
            return Math.min(100.0, 80.0 + bonus);
        } else {
            // Penalty for insufficient experience
            double ratio = (double) candidateExperience / requiredExperience;
            return ratio * 80.0; // Max 80% if experience is less than required
        }
    }

    /**
     * Calculate education score
     * @param candidate Candidate data
     * @return Education score (0-100)
     */
    private double calculateEducationScore(CandidateDTO candidate) {
        String education = candidate.getEducation();
        if (education == null || education.trim().isEmpty()) {
            return 50.0; // Default score
        }

        String educationLower = education.toLowerCase();
        
        if (educationLower.contains("phd") || educationLower.contains("doctorate")) {
            return 100.0;
        } else if (educationLower.contains("master") || educationLower.contains("mba")) {
            return 85.0;
        } else if (educationLower.contains("bachelor") || educationLower.contains("degree")) {
            return 70.0;
        } else if (educationLower.contains("diploma") || educationLower.contains("certificate")) {
            return 55.0;
        } else {
            return 40.0;
        }
    }

    /**
     * Extract candidate skills (simulated)
     * In a real system, this would come from resume parsing
     * @param candidate Candidate data
     * @return List of candidate skills
     */
    private List<String> extractCandidateSkills(CandidateDTO candidate) {
        // Simulated skill extraction based on current position and education
        // In reality, this would come from parsed resume data
        String position = candidate.getCurrentPosition();
        String education = candidate.getEducation();
        
        // Simple simulation - extract common tech skills
        String combinedText = ((position != null ? position : "") + " " + 
                             (education != null ? education : "")).toLowerCase();
        
        return Arrays.asList("java", "python", "javascript", "sql", "spring", "react", 
                           "docker", "kubernetes", "aws", "mysql")
                .stream()
                .filter(skill -> combinedText.contains(skill))
                .collect(Collectors.toList());
    }
}