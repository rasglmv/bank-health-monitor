package ru.bank.monitor.web;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.bank.monitor.dto.MonitoredServiceRequest;
import ru.bank.monitor.dto.MonitoredServiceResponse;
import ru.bank.monitor.service.MonitoredServiceService;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class MonitoredServiceController {

    private final MonitoredServiceService service;

    public MonitoredServiceController(MonitoredServiceService service) {
        this.service = service;
    }

    @GetMapping
    public List<MonitoredServiceResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public MonitoredServiceResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public MonitoredServiceResponse create(@Valid @RequestBody MonitoredServiceRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public MonitoredServiceResponse update(@PathVariable Long id,
                                           @Valid @RequestBody MonitoredServiceRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}