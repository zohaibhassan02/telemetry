package com.quantifeel.common;

/** Thrown when creating an entity that violates a uniqueness rule. Mapped to HTTP 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
