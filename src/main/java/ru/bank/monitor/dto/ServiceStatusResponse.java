package ru.bank.monitor.dto;

public record ServiceStatusResponse(
        Long serviceId,
        String name,
        String status
) {
}