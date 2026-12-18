package ru.bank.monitor.service;

import org.springframework.stereotype.Service;
import ru.bank.monitor.domain.HealthCheck;
import ru.bank.monitor.domain.HealthStatus;
import ru.bank.monitor.domain.MonitoredService;
import ru.bank.monitor.dto.DowntimePeriodDto;
import ru.bank.monitor.dto.StatsResponse;
import ru.bank.monitor.exception.NotFoundException;
import ru.bank.monitor.repository.HealthCheckRepository;
import ru.bank.monitor.repository.MonitoredServiceRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    private final HealthCheckRepository healthCheckRepository;
    private final MonitoredServiceRepository serviceRepository;

    public StatsService(HealthCheckRepository healthCheckRepository,
                        MonitoredServiceRepository serviceRepository) {
        this.healthCheckRepository = healthCheckRepository;
        this.serviceRepository = serviceRepository;
    }

    public StatsResponse getStats(Long serviceId, LocalDateTime from, LocalDateTime to) {
        MonitoredService service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new NotFoundException("Service not found: " + serviceId));

        List<HealthCheck> checks = healthCheckRepository
                .findByServiceIdAndCheckedAtBetweenOrderByCheckedAtAsc(serviceId, from, to);

        long total = checks.size();
        long upCount = checks.stream()
                .filter(c -> c.getStatus() == HealthStatus.UP)
                .count();

        double availabilityPercent = total == 0 ? 0.0 : (upCount * 100.0) / total;

        Map<String, Long> breakdown = new LinkedHashMap<>();
        for (HealthCheck check : checks) {
            breakdown.merge(check.getStatus().name(), 1L, Long::sum);
        }

        List<DowntimePeriodDto> downtimePeriods = buildDowntimePeriods(checks);

        return new StatsResponse(
                service.getId(),
                service.getName(),
                from,
                to,
                total,
                upCount,
                Math.round(availabilityPercent * 100.0) / 100.0,
                downtimePeriods,
                breakdown
        );
    }

    private List<DowntimePeriodDto> buildDowntimePeriods(List<HealthCheck> checks) {
        List<DowntimePeriodDto> periods = new ArrayList<>();
        if (checks.isEmpty()) return periods;

        LocalDateTime periodStart = null;
        String periodStatus = null;

        for (HealthCheck check : checks) {
            boolean isDown = check.getStatus() != HealthStatus.UP;

            if (isDown) {
                if (periodStart == null) {
                    periodStart = check.getCheckedAt();
                    periodStatus = check.getStatus().name();
                }
            } else {
                if (periodStart != null) {
                    periods.add(new DowntimePeriodDto(periodStart, check.getCheckedAt(), periodStatus));
                    periodStart = null;
                    periodStatus = null;
                }
            }
        }

        if (periodStart != null) {
            periods.add(new DowntimePeriodDto(
                    periodStart,
                    checks.get(checks.size() - 1).getCheckedAt(),
                    periodStatus
            ));
        }

        return periods;
    }
}