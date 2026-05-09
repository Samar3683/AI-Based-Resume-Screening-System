package com.recruitment.business.services;

import com.recruitment.business.interfaces.InterviewService;
import com.recruitment.dal.dao.InterviewDAO;
import com.recruitment.dal.dao.CandidateDAO;
import com.recruitment.dal.dao.JobPostDAO;
import com.recruitment.dto.InterviewDTO;
import com.recruitment.entities.Interview;
import com.recruitment.entities.Candidate;
import com.recruitment.entities.JobPost;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Interview Service Implementation
 * Handles interview business logic and validation
 */
public class InterviewServiceImpl implements InterviewService {
    private static final Logger logger = LoggerUtil.getLogger(InterviewServiceImpl.class);
    
    private final InterviewDAO interviewDAO;
    private final CandidateDAO candidateDAO;
    private final JobPostDAO jobPostDAO;

    public InterviewServiceImpl(InterviewDAO interviewDAO, CandidateDAO candidateDAO, JobPostDAO jobPostDAO) {
        this.interviewDAO = interviewDAO;
        this.candidateDAO = candidateDAO;
        this.jobPostDAO = jobPostDAO;
    }

    @Override
    public InterviewDTO scheduleInterview(Long candidateId, Long jobId, String dateTime, String type) {
        if (!validateScheduleData(candidateId, jobId, dateTime, type)) {
            return null;
        }

        try {
            // Verify candidate exists
            Optional<Candidate> candidate = candidateDAO.findById(candidateId);
            if (candidate.isEmpty()) {
                logger.warn("Cannot schedule interview: Candidate not found - {}", candidateId);
                return null;
            }

            // Verify job exists
            Optional<JobPost> job = jobPostDAO.findById(jobId);
            if (job.isEmpty()) {
                logger.warn("Cannot schedule interview: Job not found - {}", jobId);
                return null;
            }

            // Parse date time
            LocalDateTime scheduledDateTime = parseDateTime(dateTime);
            if (scheduledDateTime == null) {
                logger.warn("Cannot schedule interview: Invalid date time format - {}", dateTime);
                return null;
            }

            // Check if date is in the future
            if (scheduledDateTime.isBefore(LocalDateTime.now())) {
                logger.warn("Cannot schedule interview: Date time is in the past - {}", dateTime);
                return null;
            }

            Interview interview = new Interview();
            interview.setCandidateId(candidateId);
            interview.setJobId(jobId);
            interview.setScheduledDateTime(scheduledDateTime);
            interview.setInterviewType(type.toUpperCase());
            interview.setStatus("SCHEDULED");
            interview.setNotes("");
            interview.setInterviewerName(""); // Will be set later
            interview.setActive(true);

            Long interviewId = interviewDAO.create(interview);
            
            if (interviewId != null) {
                interview.setId(interviewId);
                logger.info("Interview scheduled successfully with ID: {}", interviewId);
                return convertToDTO(interview, candidate.get().getFullName(), job.get().getTitle());
            } else {
                logger.error("Failed to schedule interview");
                return null;
            }

        } catch (Exception e) {
            logger.error("Error scheduling interview for candidate: {} and job: {}", candidateId, jobId, e);
            return null;
        }
    }

    @Override
    public InterviewDTO updateInterview(InterviewDTO interviewDTO) {
        if (interviewDTO.getId() == null) {
            logger.warn("Cannot update interview: ID is null");
            return null;
        }

        try {
            Optional<Interview> existingInterview = interviewDAO.findById(interviewDTO.getId());
            if (existingInterview.isEmpty()) {
                logger.warn("Interview not found for update with ID: {}", interviewDTO.getId());
                return null;
            }

            Interview interview = convertToEntity(interviewDTO);
            interview.setCreatedAt(existingInterview.get().getCreatedAt()); // Preserve creation date
            
            boolean success = interviewDAO.update(interview);
            
            if (success) {
                logger.info("Interview updated successfully: {}", interviewDTO.getId());
                return interviewDTO;
            } else {
                logger.error("Failed to update interview: {}", interviewDTO.getId());
                return null;
            }

        } catch (Exception e) {
            logger.error("Error updating interview: {}", interviewDTO.getId(), e);
            return null;
        }
    }

    @Override
    public InterviewDTO getInterviewById(Long interviewId) {
        if (interviewId == null) {
            logger.warn("Cannot get interview: ID is null");
            return null;
        }

        try {
            Optional<Interview> interview = interviewDAO.findById(interviewId);
            
            if (interview.isPresent()) {
                return convertToDTOWithNames(interview.get());
            } else {
                logger.info("Interview not found with ID: {}", interviewId);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error getting interview by ID: {}", interviewId, e);
            return null;
        }
    }

    @Override
    public List<InterviewDTO> getInterviewsForCandidate(Long candidateId) {
        if (candidateId == null) {
            logger.warn("Cannot get interviews: Candidate ID is null");
            return List.of();
        }

        try {
            List<Interview> interviews = interviewDAO.findByCandidateId(candidateId);
            return interviews.stream()
                    .map(this::convertToDTOWithNames)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting interviews for candidate: {}", candidateId, e);
            return List.of();
        }
    }

    @Override
    public List<InterviewDTO> getInterviewsForJob(Long jobId) {
        if (jobId == null) {
            logger.warn("Cannot get interviews: Job ID is null");
            return List.of();
        }

        try {
            List<Interview> interviews = interviewDAO.findByJobId(jobId);
            return interviews.stream()
                    .map(this::convertToDTOWithNames)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting interviews for job: {}", jobId, e);
            return List.of();
        }
    }

    @Override
    public boolean updateInterviewStatus(Long interviewId, String status) {
        if (interviewId == null || status == null || status.trim().isEmpty()) {
            logger.warn("Cannot update interview status: Invalid parameters");
            return false;
        }

        try {
            boolean success = interviewDAO.updateStatus(interviewId, status.toUpperCase());
            
            if (success) {
                logger.info("Interview status updated successfully: {} to {}", interviewId, status);
            } else {
                logger.warn("Failed to update interview status: {}", interviewId);
            }
            
            return success;

        } catch (Exception e) {
            logger.error("Error updating interview status: {}", interviewId, e);
            return false;
        }
    }

    @Override
    public boolean addInterviewNotes(Long interviewId, String notes) {
        if (interviewId == null) {
            logger.warn("Cannot add interview notes: Interview ID is null");
            return false;
        }

        try {
            boolean success = interviewDAO.updateNotes(interviewId, notes != null ? notes : "");
            
            if (success) {
                logger.info("Interview notes updated successfully: {}", interviewId);
            } else {
                logger.warn("Failed to update interview notes: {}", interviewId);
            }
            
            return success;

        } catch (Exception e) {
            logger.error("Error updating interview notes: {}", interviewId, e);
            return false;
        }
    }

    @Override
    public boolean cancelInterview(Long interviewId) {
        return updateInterviewStatus(interviewId, "CANCELLED");
    }

    @Override
    public List<InterviewDTO> getUpcomingInterviews() {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime nextWeek = now.plusDays(7);
            
            List<Interview> interviews = interviewDAO.findByDateRange(now, nextWeek);
            return interviews.stream()
                    .filter(interview -> "SCHEDULED".equals(interview.getStatus()))
                    .map(this::convertToDTOWithNames)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting upcoming interviews", e);
            return List.of();
        }
    }

    @Override
    public List<InterviewDTO> getInterviewsByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return List.of();
        }

        try {
            List<Interview> interviews = interviewDAO.findByStatus(status.toUpperCase());
            return interviews.stream()
                    .map(this::convertToDTOWithNames)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            logger.error("Error getting interviews by status: {}", status, e);
            return List.of();
        }
    }

    /**
     * Validate interview scheduling data
     */
    private boolean validateScheduleData(Long candidateId, Long jobId, String dateTime, String type) {
        if (candidateId == null) {
            logger.warn("Validation failed: Candidate ID is required");
            return false;
        }

        if (jobId == null) {
            logger.warn("Validation failed: Job ID is required");
            return false;
        }

        if (dateTime == null || dateTime.trim().isEmpty()) {
            logger.warn("Validation failed: Date time is required");
            return false;
        }

        if (type == null || type.trim().isEmpty()) {
            logger.warn("Validation failed: Interview type is required");
            return false;
        }

        String typeUpper = type.toUpperCase();
        if (!typeUpper.equals("PHONE") && !typeUpper.equals("VIDEO") && !typeUpper.equals("IN_PERSON")) {
            logger.warn("Validation failed: Invalid interview type - {}", type);
            return false;
        }

        return true;
    }

    /**
     * Parse date time string to LocalDateTime
     */
    private LocalDateTime parseDateTime(String dateTime) {
        try {
            // Try different formats
            DateTimeFormatter[] formatters = {
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")
            };

            for (DateTimeFormatter formatter : formatters) {
                try {
                    return LocalDateTime.parse(dateTime, formatter);
                } catch (DateTimeParseException ignored) {
                    // Try next format
                }
            }
            
            return null;
            
        } catch (Exception e) {
            logger.warn("Error parsing date time: {}", dateTime, e);
            return null;
        }
    }

    /**
     * Convert Interview entity to InterviewDTO with names
     */
    private InterviewDTO convertToDTOWithNames(Interview interview) {
        String candidateName = "";
        String jobTitle = "";

        try {
            Optional<Candidate> candidate = candidateDAO.findById(interview.getCandidateId());
            if (candidate.isPresent()) {
                candidateName = candidate.get().getFullName();
            }

            Optional<JobPost> job = jobPostDAO.findById(interview.getJobId());
            if (job.isPresent()) {
                jobTitle = job.get().getTitle();
            }
        } catch (Exception e) {
            logger.warn("Error fetching names for interview DTO: {}", interview.getId(), e);
        }

        return convertToDTO(interview, candidateName, jobTitle);
    }

    /**
     * Convert Interview entity to InterviewDTO
     */
    private InterviewDTO convertToDTO(Interview interview, String candidateName, String jobTitle) {
        return new InterviewDTO(
            interview.getId(),
            interview.getCandidateId(),
            interview.getJobId(),
            candidateName,
            jobTitle,
            interview.getScheduledDateTime(),
            interview.getInterviewType(),
            interview.getStatus(),
            interview.getNotes(),
            interview.getInterviewerName(),
            interview.getCreatedAt(),
            interview.getUpdatedAt()
        );
    }

    /**
     * Convert InterviewDTO to Interview entity
     */
    private Interview convertToEntity(InterviewDTO dto) {
        Interview interview = new Interview();
        interview.setId(dto.getId());
        interview.setCandidateId(dto.getCandidateId());
        interview.setJobId(dto.getJobId());
        interview.setScheduledDateTime(dto.getScheduledDateTime());
        interview.setInterviewType(dto.getInterviewType());
        interview.setStatus(dto.getStatus());
        interview.setNotes(dto.getNotes());
        interview.setInterviewerName(dto.getInterviewerName());
        interview.setCreatedAt(dto.getCreatedAt());
        interview.setUpdatedAt(LocalDateTime.now());
        interview.setActive(true);
        return interview;
    }
}