package com.frontreact.api.response;

import java.time.LocalDateTime;


public record UserResponse(
    String id,
    String email,
    String fullName,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
