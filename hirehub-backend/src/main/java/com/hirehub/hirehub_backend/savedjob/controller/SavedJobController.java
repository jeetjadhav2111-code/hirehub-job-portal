
package com.hirehub.hirehub_backend.savedjob.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.hirehub.hirehub_backend.savedjob.dto.SavedJobResponse;
import com.hirehub.hirehub_backend.savedjob.service.SavedJobService;

@RestController
@RequestMapping("/api/v1/saved-jobs")
@PreAuthorize("hasRole('JOB_SEEKER')")
public class SavedJobController {

    private final SavedJobService savedJobService;

    public SavedJobController(SavedJobService savedJobService) {
        this.savedJobService = savedJobService;
    }

    // Save a job.
    @PostMapping("/{jobId}")
    public ResponseEntity<SavedJobResponse> saveJob(
            @PathVariable Long jobId) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedJobService.saveJob(jobId));
    }

    // Get all saved jobs of the logged-in candidate.
    @GetMapping("/my")
    public ResponseEntity<List<SavedJobResponse>> getMySavedJobs() {

        return ResponseEntity.ok(
                savedJobService.getMySavedJobs());
    }

    // Remove a saved job.
    @DeleteMapping("/{savedJobId}")
    public ResponseEntity<Void> removeSavedJob(
            @PathVariable Long savedJobId) {

        savedJobService.removeSavedJob(savedJobId);

        return ResponseEntity.noContent().build();
    }
}
