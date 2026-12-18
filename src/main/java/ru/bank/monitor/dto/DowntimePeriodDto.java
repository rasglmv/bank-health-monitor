package ru.bank.monitor.dto;

import java.time.LocalDateTime;

public record DowntimePeriodDto(
        LocalDateTime from,
        LocalDateTime to,
        String status
) {
}