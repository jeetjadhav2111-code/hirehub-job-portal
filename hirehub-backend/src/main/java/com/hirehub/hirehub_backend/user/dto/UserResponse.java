
package com.hirehub.hirehub_backend.user.dto;

import java.time.LocalDateTime;

public record UserResponse(

    Long id,
    String fullName,
    String email,
    String role,
    boolean enabled,
    LocalDateTime createdAt

) {
}
