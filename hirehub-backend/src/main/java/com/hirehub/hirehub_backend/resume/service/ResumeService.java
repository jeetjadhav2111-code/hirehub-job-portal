
package com.hirehub.hirehub_backend.resume.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hirehub.hirehub_backend.resume.dto.ResumeResponse;
import com.hirehub.hirehub_backend.resume.entity.Resume;
import com.hirehub.hirehub_backend.resume.repository.ResumeRepository;
import com.hirehub.hirehub_backend.user.entity.User;
import com.hirehub.hirehub_backend.user.repository.UserRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    // Default folder where uploaded PDF resumes will be stored.
    @Value("${app.file.upload-dir:uploads/resumes}")
    private String uploadDir;

    // Constructor injection.
    public ResumeService(ResumeRepository resumeRepository,
                         UserRepository userRepository) {
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
    }

    // Get the currently logged-in JOB_SEEKER.
    private User getCurrentJobSeeker() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only JOB_SEEKER can manage resumes");
        }

        return user;
    }

    // Convert Resume entity into response DTO.
    // File path is not exposed to the client.
    private ResumeResponse mapToResponse(Resume resume) {

        return new ResumeResponse(
                resume.getId(),
                resume.getFileName(),
                resume.getContentType(),
                resume.getFileSize(),
                resume.getUser().getId(),
                resume.getCreatedAt(),
                resume.getUpdatedAt()
        );
    }

    // Upload a PDF resume.
    @Transactional
    public ResumeResponse uploadResume(MultipartFile file) {

        User user = getCurrentJobSeeker();

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a PDF file");
        }

        // Maximum allowed file size is 5 MB.
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size must not exceed 5 MB");
        }

        String originalFileName = file.getOriginalFilename();

        // Only PDF files are allowed.
        if (originalFileName == null ||
                !originalFileName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        try {
            // Verify the actual PDF file signature.
            byte[] signature = new byte[5];

            try (InputStream inputStream = file.getInputStream()) {
                int bytesRead = inputStream.read(signature);

                if (bytesRead != 5 ||
                        !new String(signature).equals("%PDF-")) {
                    throw new IllegalArgumentException(
                            "Invalid PDF file");
                }
            }

            // Generate a unique filename to avoid overwriting files.
            String storedFileName = UUID.randomUUID() + ".pdf";

            Path uploadPath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Path targetPath = uploadPath.resolve(storedFileName)
                    .normalize();

            // Prevent saving files outside the upload directory.
            if (!targetPath.startsWith(uploadPath)) {
                throw new IllegalArgumentException("Invalid file path");
            }

            // Create upload directory if it does not exist.
            Files.createDirectories(uploadPath);

            // Save the PDF file on the server.
            Files.copy(
                    file.getInputStream(),
                    targetPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            // Save file information in the database.
            Resume resume = new Resume();

            resume.setFileName(originalFileName);
            resume.setFilePath(targetPath.toString());
            resume.setContentType("application/pdf");
            resume.setFileSize(file.getSize());
            resume.setUser(user);

            Resume savedResume = resumeRepository.save(resume);

            return mapToResponse(savedResume);

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload resume", e);
        }
    }

    // Get all resumes belonging to the logged-in candidate.
    @Transactional(readOnly = true)
    public List<ResumeResponse> getMyResumes() {

        User user = getCurrentJobSeeker();

        return resumeRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    

 // Download a resume belonging to the currently logged-in candidate.
 @Transactional(readOnly = true)
 public Resource downloadResume(Long id) {

     User user = getCurrentJobSeeker();

     // Find the resume and verify that it belongs to this candidate.
     Resume resume = resumeRepository.findByIdAndUser(id, user)
             .orElseThrow(() ->
                 new IllegalArgumentException("Resume not found"));

     try {
         // Convert the stored file path into a Resource.
         Path filePath = Paths.get(resume.getFilePath());

         if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
             throw new IllegalArgumentException("Resume file not found");
         }

         return new UrlResource(filePath.toUri());

     } catch (IOException e) {
         throw new RuntimeException("Failed to download resume", e);
     }
 }

    
    
    // Delete a candidate's own resume from storage and database.
    @Transactional
    public void deleteResume(Long id) {

        User user = getCurrentJobSeeker();

        Resume resume = resumeRepository.findByIdAndUser(id, user)
                .orElseThrow(() ->
                    new IllegalArgumentException("Resume not found"));

        try {
            // Delete the physical PDF file.
            Files.deleteIfExists(Paths.get(resume.getFilePath()));

            // Delete the resume record from the database.
            resumeRepository.delete(resume);

        } catch (IOException e) {
            throw new RuntimeException("Failed to delete resume", e);
        }
    }
    
    
    // ADMIN: Retrieve all uploaded resumes.
    @Transactional(readOnly = true)
    public List<ResumeResponse> getAllResumesForAdmin() {

        return resumeRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Retrieve a resume by its ID.
    @Transactional(readOnly = true)
    public ResumeResponse getResumeByIdForAdmin(Long id) {

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Resume not found"));

        return mapToResponse(resume);
    }

    // ADMIN: Retrieve all resumes uploaded by a particular user.
    @Transactional(readOnly = true)
    public List<ResumeResponse> getResumesByUserForAdmin(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        return resumeRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Download any user's resume by resume ID.
    @Transactional(readOnly = true)
    public Resource downloadResumeForAdmin(Long id) {

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Resume not found"));

        try {
            Path filePath = Paths.get(resume.getFilePath());

            if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
                throw new IllegalArgumentException("Resume file not found");
            }

            return new UrlResource(filePath.toUri());

        } catch (IOException e) {
            throw new RuntimeException("Failed to download resume", e);
        }
    }
    
}
