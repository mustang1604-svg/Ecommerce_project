package org.example.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import org.example.userservice.model.Role;

public record UpdateUserRoleRequest(@NotBlank String role) {

    public Role toRole() {
        return Role.valueOf(role.toUpperCase());
    }
}
