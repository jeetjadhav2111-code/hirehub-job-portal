package com.hirehub.hirehub_backend.admin.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hirehub.hirehub_backend.savedjob.dto.SavedJobResponse;
import com.hirehub.hirehub_backend.savedjob.service.SavedJobService;

@RestController
@RequestMapping("/api/v1/admin/saved-jobs")

// Only ADMIN users can manage saved-job records.
@PreAuthorize("hasRole('ADMIN')")
public class AdminSavedJobController {

    private final SavedJobService savedJobService;

    // Constructor injection provides SavedJobService.
    public AdminSavedJobController(SavedJobService savedJobService) {
        this.savedJobService = savedJobService;
    }

    // ADMIN: View all saved-job records.
    @GetMapping
    public List<SavedJobResponse> getAllSavedJobs() {
        return savedJobService.getAllSavedJobsForAdmin();
    }

    // ADMIN: View one saved-job record by ID.
    @GetMapping("/{id}")
    public SavedJobResponse getSavedJobById(@PathVariable Long id) {
        return savedJobService.getSavedJobByIdForAdmin(id);
    }

    // ADMIN: View saved jobs belonging to a particular user.
    @GetMapping("/user/{userId}")
    public List<SavedJobResponse> getSavedJobsByUser(
            @PathVariable Long userId) {

        return savedJobService.getSavedJobsByUserForAdmin(userId);
    }

    // ADMIN: Remove a saved-job record.
    @DeleteMapping("/{id}")
    public void removeSavedJob(@PathVariable Long id) {
        savedJobService.removeSavedJobForAdmin(id);
    }
}