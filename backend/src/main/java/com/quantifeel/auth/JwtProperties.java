package com.quantifeel.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds the {@code app.jwt.*} configuration. The secret is a Base64-encoded
 * HMAC key (>= 256 bits for HS256); see application.yml.
 *
 * @param secret       Base64-encoded HMAC signing key
 * @param expirationMs token lifetime in milliseconds
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMs) {
}
