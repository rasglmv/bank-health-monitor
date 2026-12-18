package ru.bank.monitor.dto;

public record MonitoredServiceResponse(
        Long id,
        String name,
        String healthUrl,
        String description,
        Boolean enabled,
        String currentStatus
) {
}