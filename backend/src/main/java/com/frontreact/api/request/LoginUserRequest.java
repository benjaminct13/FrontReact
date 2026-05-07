package com.frontreact.api.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginUserRequest(
    @NotBlank @Email String email,
    @NotBlank String password
) {
}
