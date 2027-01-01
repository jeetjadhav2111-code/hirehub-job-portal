
package com.hirehub.hirehub_backend.jobalert.dto;

import java.time.LocalDateTime;

public record JobAlertResponse(

    Long id,

    String keyword,

    String location,

    String employmentType,

    boolean active,

    LocalDateTime createdAt,

    LocalDateTime updatedAt

) {
}
