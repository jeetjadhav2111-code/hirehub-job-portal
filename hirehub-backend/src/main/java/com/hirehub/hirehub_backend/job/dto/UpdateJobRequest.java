package com.hirehub.hirehub_backend.job.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateJobRequest(

    @NotBlank(message = "Job title is required")
    @Size(max = 150, message = "Job title cannot exceed 150 characters")
    String title,

    @NotBlank(message = "Job description is required")
    String description,

    @NotBlank(message = "Company name is required")
    String companyName,

    @NotBlank(message = "Location is required")
    String location,

    @NotBlank(message = "Employment type is required")
    String employmentType,

    @NotNull(message = "Minimum salary is required")
    @DecimalMin(value = "0.0", message = "Minimum salary cannot be negative")
    BigDecimal salaryMin,

    @NotNull(message = "Maximum salary is required")
    @DecimalMin(value = "0.0", message = "Maximum salary cannot be negative")
    BigDecimal salaryMax,

    @NotBlank(message = "Experience level is required")
    String experienceLevel

) {
}