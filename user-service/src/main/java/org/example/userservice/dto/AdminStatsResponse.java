package org.example.userservice.dto;

public record AdminStatsResponse(
        long totalUsers,
        long adminUsers,
        long regularUsers) {
}
