
package com.hirehub.hirehub_backend.company.dto;

import java.time.LocalDateTime;

public record CompanyResponse(

    // Unique company ID.
    Long id,

    // Company information.
    String name,
    String email,
    String website,
    String industry,
    String location,
    String description,

    // Recruiter who owns the company.
    Long recruiterId,

    // Company creation and update timestamps.
    LocalDateTime createdAt,
    LocalDateTime updatedAt

) {}
