package com.quantifeel.auth.dto;

import jakarta.validation.constraints.NotBlank;

/** Credentials for token issuance. */
public record LoginRequest(
        @NotBlank String email,
        @NotBlank String password) {
}
