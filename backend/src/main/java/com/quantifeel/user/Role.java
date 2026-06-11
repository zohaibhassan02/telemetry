package com.quantifeel.user;

/**
 * Application roles. Carried in the JWT and used by method-level
 * {@code @PreAuthorize} guards (wired up in the auth build step).
 */
public enum Role {
    OPERATOR,
    ADMIN
}
