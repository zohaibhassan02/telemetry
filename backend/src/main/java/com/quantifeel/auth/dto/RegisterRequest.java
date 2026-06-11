package com.quantifeel.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * New-account request. Self-registration always creates an {@code OPERATOR};
 * the role is never client-supplied, so a caller can't grant itself ADMIN.
 */
public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 100, message = "password must be 8-100 characters") String password) {
}
