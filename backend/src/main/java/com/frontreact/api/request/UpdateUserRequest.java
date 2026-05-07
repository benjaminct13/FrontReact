package com.frontreact.api.request;

import com.frontreact.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    @NotBlank @Email String email,
    @NotBlank @Size(max = 120) String fullName,
    @NotBlank @StrongPassword String password
) {
}
