
package com.hirehub.hirehub_backend.company.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateCompanyRequest(

    // Allows the recruiter to update the company name.
    @Size(max = 150)
    String name,

    // Allows updating the company email.
    @Email(message = "Please provide a valid company email")
    @Size(max = 150)
    String email,

    // Allows updating the company website.
    @Size(max = 255)
    String website,

    // Allows updating the industry.
    @Size(max = 100)
    String industry,

    // Allows updating the company location.
    @Size(max = 150)
    String location,

    // Allows updating the company description.
    @Size(max = 2000)
    String description

) {}
