package org.example.common.security;

public record AuthenticatedUser(
        Long userId,
        String username,
        String role) {
}
