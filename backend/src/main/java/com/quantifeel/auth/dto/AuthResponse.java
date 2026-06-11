package com.quantifeel.auth.dto;

import com.quantifeel.user.Role;

/**
 * Issued token plus the minimal identity a client needs to render the session.
 * The password hash is never included.
 *
 * @param token       the signed JWT
 * @param tokenType   always {@code Bearer}
 * @param expiresInMs token lifetime in milliseconds
 * @param email       the authenticated user's email
 * @param role        the authenticated user's role
 */
public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        String email,
        Role role) {

    public static AuthResponse bearer(String token, long expiresInMs, String email, Role role) {
        return new AuthResponse(token, "Bearer", expiresInMs, email, role);
    }
}
