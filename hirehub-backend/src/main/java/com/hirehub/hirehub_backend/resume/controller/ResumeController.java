package com.hirehub.hirehub_backend.resume.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hirehub.hirehub_backend.resume.service.ResumeService;
import com.hirehub.hirehub_backend.resume.dto.ResumeResponse;
import com.hirehub.hirehub_backend.resume.service.*;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;

@RestController
@RequestMapping("/api/v1/resumes")
@PreAuthorize("hasRole('JOB_SEEKER')")
public class ResumeController {

    private final ResumeService resumeService;

    // Constructor injection provides the resume service.
    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    // Uploads a PDF resume using multipart/form-data.
    @PostMapping("/upload")
    public ResponseEntity<ResumeResponse> uploadResume(
            @RequestParam("file") MultipartFile file) {

        ResumeResponse response = resumeService.uploadResume(file);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Returns all resumes uploaded by the authenticated job seeker.
    @GetMapping("/my")
    public ResponseEntity<List<ResumeResponse>> getMyResumes() {

        return ResponseEntity.ok(resumeService.getMyResumes());
    }

    // Deletes a resume owned by the authenticated job seeker.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResume(@PathVariable Long id) {

        resumeService.deleteResume(id);

        return ResponseEntity.noContent().build();
    }

 // Download a resume PDF belonging to the logged-in candidate.
 @GetMapping("/{id}/download")
 public ResponseEntity<Resource> downloadResume(
         @PathVariable Long id) {

     Resource resource = resumeService.downloadResume(id);

     // Tell the browser/Postman to download the response as a PDF.
     return ResponseEntity.ok()
             .contentType(MediaType.APPLICATION_PDF)
             .header(
                 HttpHeaders.CONTENT_DISPOSITION,
                 "attachment; filename=\"resume.pdf\""
             )
             .body(resource);
 }
}
