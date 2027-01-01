package com.hirehub.hirehub_backend.job.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.hirehub.hirehub_backend.job.dto.CreateJobRequest;
import com.hirehub.hirehub_backend.job.dto.JobResponse;
import com.hirehub.hirehub_backend.job.dto.UpdateJobRequest;
import com.hirehub.hirehub_backend.job.controller.*;
import com.hirehub.hirehub_backend.job.service.JobService;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // Create a new job
    @PreAuthorize("hasRole('RECRUITER')")
    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody CreateJobRequest request,
            Authentication authentication) {

        String recruiterEmail = authentication.getName();

        JobResponse response = jobService.createJob(request, recruiterEmail);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    
 // Get all active jobs - accessible to authenticated users
    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllActiveJobs() {

        List<JobResponse> jobs = jobService.getAllActiveJobs();

        return ResponseEntity.ok(jobs);
    }
    
 // Get job details by ID
    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobById(
            @PathVariable Long id) {

        JobResponse job = jobService.getJobById(id);

        return ResponseEntity.ok(job);
    }
    
    
 // Get all jobs posted by the authenticated recruiter
    @PreAuthorize("hasRole('RECRUITER')")
    @GetMapping("/my-jobs")
    public ResponseEntity<List<JobResponse>> getRecruiterJobs(
            Authentication authentication) {

        String recruiterEmail = authentication.getName();

        List<JobResponse> jobs =
                jobService.getRecruiterJobs(recruiterEmail);

        return ResponseEntity.ok(jobs);
    }
    
    
    
 // Search active jobs by title
    @GetMapping("/search/title")
    public ResponseEntity<List<JobResponse>> searchJobsByTitle(
            @RequestParam String title) {

        List<JobResponse> jobs =
                jobService.searchJobsByTitle(title);

        return ResponseEntity.ok(jobs);
    }
    
    
 // Search active jobs by location
    @GetMapping("/search/location")
    public ResponseEntity<List<JobResponse>> searchJobsByLocation(
            @RequestParam String location) {

        List<JobResponse> jobs =
                jobService.searchJobsByLocation(location);

        return ResponseEntity.ok(jobs);
    }
    
 // Update complete job details
    @PreAuthorize("hasRole('RECRUITER')")
    @PutMapping("/{id}")
    public ResponseEntity<JobResponse> updateJob(

            @PathVariable Long id,

            @Valid @RequestBody UpdateJobRequest request,

            Authentication authentication) {

        // Get logged-in recruiter's email
        String recruiterEmail = authentication.getName();

        // Update job details
        JobResponse response =
                jobService.updateJob(id, request, recruiterEmail);

        return ResponseEntity.ok(response);
    }
}