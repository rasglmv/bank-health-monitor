package ru.bank.monitor.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record StatsResponse(
        Long serviceId,
        String serviceName,
        LocalDateTime from,
        LocalDateTime to,
        long totalChecks,
        long upChecks,
        double availabilityPercent,
        List<DowntimePeriodDto> downtimePeriods,
        Map<String, Long> statusBreakdown
) {
}