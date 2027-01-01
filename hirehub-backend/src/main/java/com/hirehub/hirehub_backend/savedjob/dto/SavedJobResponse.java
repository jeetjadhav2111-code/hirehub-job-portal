
package com.hirehub.hirehub_backend.savedjob.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SavedJobResponse(

    Long id,
    Long jobId,
    String jobTitle,
    String companyName,
    String location,
    String employmentType,
    BigDecimal salaryMin,
    BigDecimal salaryMax,
    LocalDateTime savedAt

) {
}
