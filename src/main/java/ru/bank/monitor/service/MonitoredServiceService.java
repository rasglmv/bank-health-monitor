package ru.bank.monitor.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bank.monitor.domain.MonitoredService;
import ru.bank.monitor.dto.MonitoredServiceRequest;
import ru.bank.monitor.dto.MonitoredServiceResponse;
import ru.bank.monitor.exception.BadRequestException;
import ru.bank.monitor.exception.NotFoundException;
import ru.bank.monitor.repository.HealthCheckRepository;
import ru.bank.monitor.repository.MonitoredServiceRepository;

import java.util.List;

@Service
public class MonitoredServiceService {

    private final MonitoredServiceRepository serviceRepository;
    private final HealthCheckRepository healthCheckRepository;

    public MonitoredServiceService(MonitoredServiceRepository serviceRepository,
                                   HealthCheckRepository healthCheckRepository) {
        this.serviceRepository = serviceRepository;
        this.healthCheckRepository = healthCheckRepository;
    }

    public List<MonitoredServiceResponse> findAll() {
        return serviceRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public MonitoredServiceResponse findById(Long id) {
        MonitoredService service = serviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Service not found: " + id));
        return toResponse(service);
    }

    @Transactional
    public MonitoredServiceResponse create(MonitoredServiceRequest request) {
        if (serviceRepository.existsByName(request.name())) {
            throw new BadRequestException("Service with name already exists: " + request.name());
        }
        MonitoredService service = new MonitoredService();
        apply(service, request);
        serviceRepository.save(service);
        return toResponse(service);
    }

    @Transactional
    public MonitoredServiceResponse update(Long id, MonitoredServiceRequest request) {
        MonitoredService service = serviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Service not found: " + id));
        apply(service, request);
        serviceRepository.save(service);
        return toResponse(service);
    }

    @Transactional
    public void delete(Long id) {
        if (!serviceRepository.existsById(id)) {
            throw new NotFoundException("Service not found: " + id);
        }
        serviceRepository.deleteById(id);
    }

    private void apply(MonitoredService service, MonitoredServiceRequest request) {
        service.setName(request.name());
        service.setHealthUrl(request.healthUrl());
        service.setDescription(request.description());
        service.setEnabled(request.enabled() == null || request.enabled());
    }

    private MonitoredServiceResponse toResponse(MonitoredService service) {
        String currentStatus = healthCheckRepository
                .findFirstByServiceIdOrderByCheckedAtDesc(service.getId())
                .map(check -> check.getStatus().name())
                .orElse(null);

        return new MonitoredServiceResponse(
                service.getId(),
                service.getName(),
                service.getHealthUrl(),
                service.getDescription(),
                service.getEnabled(),
                currentStatus
        );
    }
}