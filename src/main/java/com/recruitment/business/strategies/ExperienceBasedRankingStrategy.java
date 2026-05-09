package com.recruitment.business.strategies;

import com.recruitment.constants.ApplicationConstants;
import com.recruitment.dto.CandidateDTO;
import com.recruitment.dto.JobDTO;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

/**
 * Experience-Based Ranking Strategy
 * Prioritizes years of experience over other factors
 */
public class ExperienceBasedRankingStrategy implements RankingStrategy {
    private static final Logger logger = LoggerUtil.getLogger(ExperienceBasedRankingStrategy.class);
    
    private static final double EXPERIENCE_WEIGHT = 0.60;
    private static final double SKILLS_WEIGHT = 0.25;
    private static final double EDUCATION_WEIGHT = 0.15;

    @Override
    public double calculateScore(CandidateDTO candidate, JobDTO job) {
        if (candidate == null || job == null) {
            logger.warn("Null candidate or job provided for ranking");
            return 0.0;
        }

        try {
            double experienceScore = calculateExperienceScore(candidate, job);
            double skillsScore = calculateBasicSkillsScore(candidate, job);
            double educationScore = calculateEducationScore(candidate);

            double totalScore = (experienceScore * EXPERIENCE_WEIGHT) + 
                              (skillsScore * SKILLS_WEIGHT) + 
                              (educationScore * EDUCATION_WEIGHT);

            return Math.max(ApplicationConstants.MIN_SCORE, 
                          Math.min(ApplicationConstants.MAX_SCORE, totalScore));

        } catch (Exception e) {
            logger.error("Error calculating experience-based score for candidate: {}", 
                        candidate.getId(), e);
            return 0.0;
        }
    }

    @Override
    public String getStrategyName() {
        return "EXPERIENCE_BASED";
    }

    @Override
    public String getDescription() {
        return "Prioritizes years of experience with 60% weight on experience";
    }

    /**
     * Calculate experience score with heavy weighting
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
            // Score based on absolute experience when no requirement
            return Math.min(100.0, candidateExperience * 10.0);
        }

        if (candidateExperience >= requiredExperience) {
            // Base score for meeting requirement
            double baseScore = 70.0;
            
            // Bonus for additional experience
            int extraYears = candidateExperience - requiredExperience;
            double bonus = Math.min(30.0, extraYears * 3.0);
            
            return baseScore + bonus;
        } else {
            // Penalty for insufficient experience
            double ratio = (double) candidateExperience / requiredExperience;
            return ratio * 60.0; // Significant penalty for lack of experience
        }
    }

    /**
     * Calculate basic skills score (simplified for experience-focused strategy)
     * @param candidate Candidate data
     * @param job Job requirements
     * @return Skills score (0-100)
     */
    private double calculateBasicSkillsScore(CandidateDTO candidate, JobDTO job) {
        String requiredSkills = job.getRequiredSkills();
        if (requiredSkills == null || requiredSkills.trim().isEmpty()) {
            return 75.0; // Default score when no skills specified
        }

        // Simplified skills matching for experience-based strategy
        String currentPosition = candidate.getCurrentPosition();
        if (currentPosition == null) {
            return 50.0;
        }

        String positionLower = currentPosition.toLowerCase();
        String skillsLower = requiredSkills.toLowerCase();
        
        // Basic keyword matching
        String[] keywords = skillsLower.split("[,\\s]+");
        int matches = 0;
        
        for (String keyword : keywords) {
            if (keyword.length() > 2 && positionLower.contains(keyword.trim())) {
                matches++;
            }
        }
        
        if (keywords.length == 0) {
            return 75.0;
        }
        
        double matchRatio = (double) matches / keywords.length;
        return 50.0 + (matchRatio * 50.0); // Score between 50-100
    }

    /**
     * Calculate education score
     * @param candidate Candidate data
     * @return Education score (0-100)
     */
    private double calculateEducationScore(CandidateDTO candidate) {
        String education = candidate.getEducation();
        if (education == null || education.trim().isEmpty()) {
            return 60.0; // Default score for experience-based strategy
        }

        String educationLower = education.toLowerCase();
        
        if (educationLower.contains("phd") || educationLower.contains("doctorate")) {
            return 100.0;
        } else if (educationLower.contains("master") || educationLower.contains("mba")) {
            return 90.0;
        } else if (educationLower.contains("bachelor") || educationLower.contains("degree")) {
            return 80.0;
        } else if (educationLower.contains("diploma") || educationLower.contains("certificate")) {
            return 70.0;
        } else {
            return 60.0;
        }
    }
}