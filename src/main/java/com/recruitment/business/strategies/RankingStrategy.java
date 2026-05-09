package com.recruitment.business.strategies;

import com.recruitment.dto.CandidateDTO;
import com.recruitment.dto.JobDTO;

/**
 * Ranking Strategy interface
 * Implements Strategy pattern for different ranking algorithms
 */
public interface RankingStrategy {
    
    /**
     * Calculate ranking score for candidate against job requirements
     * @param candidate Candidate to evaluate
     * @param job Job requirements
     * @return Ranking score (0-100)
     */
    double calculateScore(CandidateDTO candidate, JobDTO job);
    
    /**
     * Get strategy name
     * @return Strategy identifier
     */
    String getStrategyName();
    
    /**
     * Get strategy description
     * @return Human-readable description
     */
    String getDescription();
}