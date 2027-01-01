
package com.hirehub.hirehub_backend.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Request DTO for changing a user's role.
public record UpdateUserRoleRequest(

    @NotBlank(message = "Role is required")
    @Pattern(
        regexp = "JOB_SEEKER|RECRUITER|ADMIN",
        message = "Role must be JOB_SEEKER, RECRUITER, or ADMIN"
    )
    String role

) {}
