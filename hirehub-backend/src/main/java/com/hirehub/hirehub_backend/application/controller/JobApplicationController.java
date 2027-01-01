package com.hirehub.hirehub_backend.application.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.hirehub.hirehub_backend.application.dto.ApplyJobRequest;
import com.hirehub.hirehub_backend.application.dto.JobApplicationResponse;
import com.hirehub.hirehub_backend.application.service.JobApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    // Constructor injection provides the application service.
    public JobApplicationController(JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Allows job seekers to apply for a specific job.
    // Returns HTTP 201 when the application is created.
    @PostMapping("/jobs/{jobId}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<JobApplicationResponse> applyForJob(
            @PathVariable Long jobId,
            @Valid @RequestBody ApplyJobRequest request) {

        JobApplicationResponse response =
                applicationService.applyForJob(jobId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Allows job seekers to view their own applications.
    @GetMapping("/my")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<List<JobApplicationResponse>> getMyApplications() {

        return ResponseEntity.ok(applicationService.getMyApplications());
    }

    // Allows recruiters to view applicants for their own job.
    @GetMapping("/jobs/{jobId}")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<List<JobApplicationResponse>> getApplicantsForJob(
            @PathVariable Long jobId) {

        return ResponseEntity.ok(applicationService.getApplicantsForJob(jobId));
    }

    // Allows recruiters to update an application's status.
    @PatchMapping("/{applicationId}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<JobApplicationResponse> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(applicationId, status));
    }
}