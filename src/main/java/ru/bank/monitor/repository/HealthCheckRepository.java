package ru.bank.monitor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bank.monitor.domain.HealthCheck;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HealthCheckRepository extends JpaRepository<HealthCheck, Long> {

    Optional<HealthCheck> findFirstByServiceIdOrderByCheckedAtDesc(Long serviceId);
    List<HealthCheck> findByServiceIdAndCheckedAtBetweenOrderByCheckedAtAsc(
            Long serviceId, LocalDateTime from, LocalDateTime to
    );
}