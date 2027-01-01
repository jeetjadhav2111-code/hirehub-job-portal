package com.hirehub.hirehub_backend.application.dto;

import jakarta.validation.constraints.Size;

// Receives optional information submitted by a candidate
// when applying for a job.
public record ApplyJobRequest(

    // Cover letter is optional, but limited to 2000 characters.
    @Size(max = 2000, message = "Cover letter cannot exceed 2000 characters")
    String coverLetter

) {
}