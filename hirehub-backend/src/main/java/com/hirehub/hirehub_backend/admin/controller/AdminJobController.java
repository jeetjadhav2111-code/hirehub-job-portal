
package com.hirehub.hirehub_backend.admin.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hirehub.hirehub_backend.job.dto.JobResponse;
import com.hirehub.hirehub_backend.job.service.JobService;

@RestController
@RequestMapping("/api/v1/admin/jobs")

// Only ADMIN users can access job management APIs.
@PreAuthorize("hasRole('ADMIN')")
public class AdminJobController {

    private final JobService jobService;

    // Constructor injection: Spring provides JobService.
    public AdminJobController(JobService jobService) {
        this.jobService = jobService;
    }

    // ADMIN: View all jobs, including inactive jobs.
    @GetMapping
    public List<JobResponse> getAllJobs() {
        return jobService.getAllJobsForAdmin();
    }

    // ADMIN: View job details by ID.
    @GetMapping("/{id}")
    public JobResponse getJobById(@PathVariable Long id) {
        return jobService.getJobByIdForAdmin(id);
    }

    // ADMIN: Activate or deactivate a job.
    @PatchMapping("/{id}/status")
    public JobResponse updateJobStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        return jobService.updateJobStatus(id, active);
    }
}
