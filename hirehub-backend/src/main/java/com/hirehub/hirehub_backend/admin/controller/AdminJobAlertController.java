
package com.hirehub.hirehub_backend.admin.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hirehub.hirehub_backend.jobalert.dto.JobAlertResponse;
import com.hirehub.hirehub_backend.jobalert.service.JobAlertService;

@RestController
@RequestMapping("/api/v1/admin/job-alerts")

// Only ADMIN users can access these endpoints.
@PreAuthorize("hasRole('ADMIN')")
public class AdminJobAlertController {

    private final JobAlertService jobAlertService;

    // Constructor injection.
    public AdminJobAlertController(JobAlertService jobAlertService) {
        this.jobAlertService = jobAlertService;
    }

    // ADMIN: View all job alerts.
    @GetMapping
    public List<JobAlertResponse> getAllJobAlerts() {
        return jobAlertService.getAllJobAlertsForAdmin();
    }

    // ADMIN: View one job alert by ID.
    @GetMapping("/{id}")
    public JobAlertResponse getJobAlertById(@PathVariable Long id) {
        return jobAlertService.getJobAlertByIdForAdmin(id);
    }

    // ADMIN: View job alerts belonging to a particular user.
    @GetMapping("/user/{userId}")
    public List<JobAlertResponse> getJobAlertsByUser(
            @PathVariable Long userId) {
        return jobAlertService.getJobAlertsByUserForAdmin(userId);
    }

    // ADMIN: View only active job alerts.
    @GetMapping("/active")
    public List<JobAlertResponse> getActiveJobAlerts() {
        return jobAlertService.getActiveJobAlertsForAdmin();
    }
}
