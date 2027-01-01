package com.hirehub.hirehub_backend.application.dto;

import java.time.LocalDateTime;

// Defines the application details returned to the frontend.
// Password and other sensitive user information are not exposed.
public record JobApplicationResponse(

    Long id,

    // Job details
    Long jobId,
    String jobTitle,
    String companyName,

    // Applicant details
    Long applicantId,
    String applicantName,
    String applicantEmail,

    // Application details
    String coverLetter,
    String status,
    LocalDateTime appliedAt,
    LocalDateTime updatedAt

) {
}