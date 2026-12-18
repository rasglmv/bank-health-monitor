package ru.bank.monitor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bank.monitor.domain.MonitoredService;

import java.util.List;
import java.util.Optional;

public interface MonitoredServiceRepository extends JpaRepository<MonitoredService, Long> {
    Optional<MonitoredService> findByName(String name);
    List<MonitoredService> findAllByEnabledTrue();
    boolean existsByName(String name);
}