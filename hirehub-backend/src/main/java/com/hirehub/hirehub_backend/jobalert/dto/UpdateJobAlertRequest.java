
package com.hirehub.hirehub_backend.jobalert.dto;

import jakarta.validation.constraints.Size;

public record UpdateJobAlertRequest(

    @Size(max = 100, message = "Keyword must not exceed 100 characters")
    String keyword,

    @Size(max = 100, message = "Location must not exceed 100 characters")
    String location,

    @Size(max = 50, message = "Employment type must not exceed 50 characters")
    String employmentType,

    Boolean active

) {
}
