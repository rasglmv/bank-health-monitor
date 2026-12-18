package ru.bank.monitor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MonitoredServiceRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 500) String healthUrl,
        @Size(max = 500) String description,
        Boolean enabled
) {
}