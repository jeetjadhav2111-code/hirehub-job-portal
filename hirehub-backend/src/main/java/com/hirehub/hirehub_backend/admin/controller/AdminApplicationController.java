
package com.hirehub.hirehub_backend.admin.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hirehub.hirehub_backend.application.dto.JobApplicationResponse;
import com.hirehub.hirehub_backend.application.service.JobApplicationService;

@RestController
@RequestMapping("/api/v1/admin/applications")

// Only ADMIN users can access application management.
@PreAuthorize("hasRole('ADMIN')")
public class AdminApplicationController {

    private final JobApplicationService applicationService;

    // Constructor injection: Spring provides JobApplicationService.
    public AdminApplicationController(
            JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // ADMIN: View all applications across the platform.
    @GetMapping
    public List<JobApplicationResponse> getAllApplications() {
        return applicationService.getAllApplicationsForAdmin();
    }

    // ADMIN: View a specific application by ID.
    @GetMapping("/{id}")
    public JobApplicationResponse getApplicationById(
            @PathVariable Long id) {
        return applicationService.getApplicationByIdForAdmin(id);
    }

    // ADMIN: Filter applications by recruitment status.
    @GetMapping("/status")
    public List<JobApplicationResponse> getApplicationsByStatus(
            @RequestParam String status) {
        return applicationService.getApplicationsByStatusForAdmin(status);
    }
}
