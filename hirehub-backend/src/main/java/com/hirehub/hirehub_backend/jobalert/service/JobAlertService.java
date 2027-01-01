
package com.hirehub.hirehub_backend.jobalert.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.hirehub.hirehub_backend.exception.ResourceNotFoundException;
import com.hirehub.hirehub_backend.jobalert.dto.CreateJobAlertRequest;
import com.hirehub.hirehub_backend.jobalert.dto.JobAlertResponse;
import com.hirehub.hirehub_backend.jobalert.dto.UpdateJobAlertRequest;
import com.hirehub.hirehub_backend.jobalert.entity.JobAlert;
import com.hirehub.hirehub_backend.jobalert.repository.JobAlertRepository;
import com.hirehub.hirehub_backend.user.entity.User;
import com.hirehub.hirehub_backend.user.repository.UserRepository;

@Service
public class JobAlertService {

    private final JobAlertRepository jobAlertRepository;
    private final UserRepository userRepository;

    public JobAlertService(
            JobAlertRepository jobAlertRepository,
            UserRepository userRepository) {

        this.jobAlertRepository = jobAlertRepository;
        this.userRepository = userRepository;
    }

    // Get the currently authenticated candidate.
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    // Create a new job alert.
    @Transactional
    public JobAlertResponse createJobAlert(CreateJobAlertRequest request) {

        if (!StringUtils.hasText(request.keyword())
                && !StringUtils.hasText(request.location())
                && !StringUtils.hasText(request.employmentType())) {

            throw new IllegalArgumentException(
                    "At least one job alert preference is required");
        }

        User user = getCurrentUser();

        JobAlert alert = new JobAlert();

        alert.setUser(user);
        alert.setKeyword(request.keyword());
        alert.setLocation(request.location());
        alert.setEmploymentType(request.employmentType());
        alert.setActive(true);

        JobAlert savedAlert = jobAlertRepository.save(alert);

        return mapToResponse(savedAlert);
    }

    // Get all job alerts of the current candidate.
    @Transactional(readOnly = true)
    public List<JobAlertResponse> getMyJobAlerts() {

        User user = getCurrentUser();

        return jobAlertRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update an existing job alert.
    @Transactional
    public JobAlertResponse updateJobAlert(
            Long alertId,
            UpdateJobAlertRequest request) {

        User user = getCurrentUser();

        JobAlert alert = jobAlertRepository
                .findByIdAndUserId(alertId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job alert not found"));

        // Update only fields provided in the request.
        if (request.keyword() != null) {
            alert.setKeyword(request.keyword());
        }

        if (request.location() != null) {
            alert.setLocation(request.location());
        }

        if (request.employmentType() != null) {
            alert.setEmploymentType(request.employmentType());
        }

        if (request.active() != null) {
            alert.setActive(request.active());
        }

        JobAlert updatedAlert = jobAlertRepository.save(alert);

        return mapToResponse(updatedAlert);
    }

    // Delete an alert belonging to the current candidate.
    @Transactional
    public void deleteJobAlert(Long alertId) {

        User user = getCurrentUser();

        JobAlert alert = jobAlertRepository
                .findByIdAndUserId(alertId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job alert not found"));

        jobAlertRepository.delete(alert);
    }
    
 // Admin: Get all job alerts, newest first.
    @Transactional(readOnly = true)
    public List<JobAlertResponse> getAllJobAlertsForAdmin() {

        return jobAlertRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Admin: Get a job alert by ID.
    @Transactional(readOnly = true)
    public JobAlertResponse getJobAlertByIdForAdmin(Long alertId) {

        JobAlert alert = jobAlertRepository.findById(alertId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job alert not found"));

        return mapToResponse(alert);
    }

    // Admin: Get all job alerts created by a specific candidate.
    @Transactional(readOnly = true)
    public List<JobAlertResponse> getJobAlertsByUserForAdmin(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }

        return jobAlertRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Admin: Get only active job alerts.
    @Transactional(readOnly = true)
    public List<JobAlertResponse> getActiveJobAlertsForAdmin() {

        return jobAlertRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Convert JobAlert entity into response DTO.
    private JobAlertResponse mapToResponse(JobAlert alert) {

        return new JobAlertResponse(
                alert.getId(),
                alert.getKeyword(),
                alert.getLocation(),
                alert.getEmploymentType(),
                alert.isActive(),
                alert.getCreatedAt(),
                alert.getUpdatedAt()
        );
    }
}
