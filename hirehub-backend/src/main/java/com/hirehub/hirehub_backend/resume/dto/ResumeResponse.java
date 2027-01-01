package com.hirehub.hirehub_backend.resume.dto;

import java.time.LocalDateTime;

public record ResumeResponse(

    // Unique resume ID.
    Long id,

    // Original uploaded file name.
    String fileName,

    // File format, such as application/pdf.
    String contentType,

    // File size in bytes.
    Long fileSize,

    // Job seeker who uploaded the resume.
    Long userId,

    // Resume upload and update timestamps.
    LocalDateTime createdAt,
    LocalDateTime updatedAt

) {}
