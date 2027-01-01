
package com.hirehub.hirehub_backend.jobalert.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.hirehub.hirehub_backend.jobalert.dto.CreateJobAlertRequest;
import com.hirehub.hirehub_backend.jobalert.dto.JobAlertResponse;
import com.hirehub.hirehub_backend.jobalert.dto.UpdateJobAlertRequest;
import com.hirehub.hirehub_backend.jobalert.service.JobAlertService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/job-alerts")
@PreAuthorize("hasRole('JOB_SEEKER')")
public class JobAlertController {

    private final JobAlertService jobAlertService;

    public JobAlertController(JobAlertService jobAlertService) {
        this.jobAlertService = jobAlertService;
    }

    // Create a new job alert.
    @PostMapping
    public ResponseEntity<JobAlertResponse> createJobAlert(
            @Valid @RequestBody CreateJobAlertRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(jobAlertService.createJobAlert(request));
    }

    // Get all job alerts of the logged-in candidate.
    @GetMapping("/my")
    public ResponseEntity<List<JobAlertResponse>> getMyJobAlerts() {

        return ResponseEntity.ok(
                jobAlertService.getMyJobAlerts());
    }

    // Update an existing job alert.
    @PutMapping("/{alertId}")
    public ResponseEntity<JobAlertResponse> updateJobAlert(
            @PathVariable Long alertId,
            @Valid @RequestBody UpdateJobAlertRequest request) {

        return ResponseEntity.ok(
                jobAlertService.updateJobAlert(alertId, request));
    }

    // Delete an existing job alert.
    @DeleteMapping("/{alertId}")
    public ResponseEntity<Void> deleteJobAlert(
            @PathVariable Long alertId) {

        jobAlertService.deleteJobAlert(alertId);

        return ResponseEntity.noContent().build();
    }
}
