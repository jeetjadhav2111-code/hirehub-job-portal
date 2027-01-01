package com.hirehub.hirehub_backend.job.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record JobResponse(

    Long id,
    String title,
    String description,
    String companyName,
    String location,
    String employmentType,
    BigDecimal salaryMin,
    BigDecimal salaryMax,
    String experienceLevel,
    boolean active,
    Long recruiterId,
    String recruiterName,
    LocalDateTime createdAt,
    LocalDateTime updatedAt

) {
}