package org.example.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    public String getCurrentUsername() {
        Object principal = getAuthentication().getPrincipal();
        if (principal instanceof AuthenticatedUser user) {
            return user.username();
        }
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        return getAuthentication().getName();
    }

    public Long getCurrentUserId() {
        Object principal = getAuthentication().getPrincipal();
        if (principal instanceof AuthenticatedUser user) {
            return user.userId();
        }
        throw new org.example.common.exception.ResourceNotFoundException("User id not available in token");
    }

    public boolean hasRole(String role) {
        return getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_" + role));
    }

    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    private Authentication getAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.example.common.exception.ResourceNotFoundException("Authenticated user not found");
        }
        return authentication;
    }

    public UserDetails getCurrentUserDetails() {
        Object principal = getAuthentication().getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails;
        }
        throw new org.example.common.exception.ResourceNotFoundException("User details not available");
    }
}
