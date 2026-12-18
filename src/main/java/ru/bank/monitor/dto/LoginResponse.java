package ru.bank.monitor.dto;

public record LoginResponse(
        String token,
        String username,
        String role
) {
}