
package com.hirehub.hirehub_backend.company.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCompanyRequest(

    // Company name is mandatory.
    @NotBlank(message = "Company name is required")
    @Size(max = 150, message = "Company name cannot exceed 150 characters")
    String name,

    // Valid company email is required.
    @NotBlank(message = "Company email is required")
    @Email(message = "Please provide a valid company email")
    @Size(max = 150)
    String email,

    // Website is optional.
    @Size(max = 255)
    String website,

    // Industry is optional.
    @Size(max = 100)
    String industry,

    // Company location is optional.
    @Size(max = 150)
    String location,

    // Company description is optional.
    @Size(max = 2000)
    String description

) {}
