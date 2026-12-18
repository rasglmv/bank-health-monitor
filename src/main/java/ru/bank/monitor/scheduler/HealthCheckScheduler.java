package ru.bank.monitor.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.bank.monitor.domain.MonitoredService;
import ru.bank.monitor.repository.MonitoredServiceRepository;
import ru.bank.monitor.service.HealthCheckExecutor;

import java.util.List;

@Component
public class HealthCheckScheduler {

    private static final Logger log = LoggerFactory.getLogger(HealthCheckScheduler.class);

    private final MonitoredServiceRepository serviceRepository;
    private final HealthCheckExecutor healthCheckExecutor;

    public HealthCheckScheduler(MonitoredServiceRepository serviceRepository,
                                HealthCheckExecutor healthCheckExecutor) {
        this.serviceRepository = serviceRepository;
        this.healthCheckExecutor = healthCheckExecutor;
    }

    @Scheduled(cron = "${monitoring.cron}")
    public void checkAllServices() {
        List<MonitoredService> services = serviceRepository.findAllByEnabledTrue();
        if (services.isEmpty()) return;

        log.info("Starting health check for {} service(s)", services.size());

        for (MonitoredService service : services) {
            try {
                var result = healthCheckExecutor.checkAndSave(service);
                log.info("Checked '{}' -> {} ({} ms)",
                        service.getName(),
                        result.getStatus(),
                        result.getResponseTimeMs());
            } catch (Exception e) {
                log.error("Error checking service '{}': {}", service.getName(), e.getMessage());
            }
        }
    }
}