package com.hirehub.hirehub_backend.admin.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hirehub.hirehub_backend.resume.dto.ResumeResponse;
import com.hirehub.hirehub_backend.resume.service.ResumeService;

@RestController
@RequestMapping("/api/v1/admin/resumes")

// Only ADMIN users can manage uploaded resumes.
@PreAuthorize("hasRole('ADMIN')")
public class AdminResumeController {

    private final ResumeService resumeService;

    // Constructor injection provides ResumeService.
    public AdminResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    // ADMIN: View all uploaded resumes.
    @GetMapping
    public List<ResumeResponse> getAllResumes() {
        return resumeService.getAllResumesForAdmin();
    }

    // ADMIN: View resume details by ID.
    @GetMapping("/{id}")
    public ResumeResponse getResumeById(@PathVariable Long id) {
        return resumeService.getResumeByIdForAdmin(id);
    }

    // ADMIN: View all resumes belonging to a particular user.
    @GetMapping("/user/{userId}")
    public List<ResumeResponse> getResumesByUser(
            @PathVariable Long userId) {

        return resumeService.getResumesByUserForAdmin(userId);
    }

    // ADMIN: Download a resume by its ID.
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable Long id) {

        Resource resource = resumeService.downloadResumeForAdmin(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"resume.pdf\""
                )
                .body(resource);
    }
}