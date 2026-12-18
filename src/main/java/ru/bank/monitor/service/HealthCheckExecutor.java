package ru.bank.monitor.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import ru.bank.monitor.domain.HealthCheck;
import ru.bank.monitor.domain.HealthStatus;
import ru.bank.monitor.domain.MonitoredService;
import ru.bank.monitor.repository.HealthCheckRepository;

import java.net.SocketTimeoutException;
import java.time.LocalDateTime;

@Service
public class HealthCheckExecutor {

    private final HealthCheckRepository healthCheckRepository;
    private final ObjectMapper objectMapper;

    @Value("${monitoring.connect-timeout-ms:3000}")
    private int connectTimeoutMs;

    @Value("${monitoring.read-timeout-ms:5000}")
    private int readTimeoutMs;

    public HealthCheckExecutor(HealthCheckRepository healthCheckRepository, ObjectMapper objectMapper) {
        this.healthCheckRepository = healthCheckRepository;
        this.objectMapper = objectMapper;
    }

    public HealthCheck checkAndSave(MonitoredService service) {
        HealthCheck check = new HealthCheck();
        check.setService(service);
        check.setCheckedAt(LocalDateTime.now());

        long start = System.currentTimeMillis();

        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(connectTimeoutMs);
            factory.setReadTimeout(readTimeoutMs);

            RestClient client = RestClient.builder()
                    .requestFactory(factory)
                    .build();

            ResponseEntity<String> response = client.get()
                    .uri(service.getHealthUrl())
                    .retrieve()
                    .toEntity(String.class);

            long duration = System.currentTimeMillis() - start;
            check.setResponseTimeMs(duration);
            check.setHttpStatus(response.getStatusCode().value());

            String body = response.getBody();
            if (body == null || body.isBlank()) {
                check.setStatus(HealthStatus.INVALID_RESPONSE);
                check.setErrorMessage("Empty response body");
            } else {
                try {
                    JsonNode root = objectMapper.readTree(body);
                    String status = root.path("status").asText("");

                    if ("UP".equalsIgnoreCase(status)) {
                        check.setStatus(HealthStatus.UP);
                    } else if ("DOWN".equalsIgnoreCase(status)) {
                        check.setStatus(HealthStatus.DOWN);
                    } else if ("OUT_OF_SERVICE".equalsIgnoreCase(status)) {
                        check.setStatus(HealthStatus.OUT_OF_SERVICE);
                    } else {
                        check.setStatus(HealthStatus.INVALID_RESPONSE);
                        check.setErrorMessage("Unexpected status: " + status);
                    }
                } catch (Exception jsonEx) {
                    check.setStatus(HealthStatus.INVALID_RESPONSE);
                    check.setErrorMessage("Invalid JSON: " + jsonEx.getMessage());
                }
            }

        } catch (HttpStatusCodeException ex) {
            long duration = System.currentTimeMillis() - start;
            check.setResponseTimeMs(duration);
            check.setHttpStatus(ex.getStatusCode().value());
            check.setStatus(HealthStatus.HTTP_ERROR);
            check.setErrorMessage("HTTP " + ex.getStatusCode().value() + ": " + ex.getStatusText());

        } catch (ResourceAccessException ex) {
            long duration = System.currentTimeMillis() - start;
            check.setResponseTimeMs(duration);

            if (ex.getCause() instanceof SocketTimeoutException) {
                check.setStatus(HealthStatus.TIMEOUT);
                check.setErrorMessage("Timeout after " + readTimeoutMs + " ms");
            } else {
                check.setStatus(HealthStatus.CONNECTION_ERROR);
                check.setErrorMessage("Connection error: " + ex.getMessage());
            }

        } catch (Exception ex) {
            long duration = System.currentTimeMillis() - start;
            check.setResponseTimeMs(duration);
            check.setStatus(HealthStatus.CONNECTION_ERROR);
            check.setErrorMessage("Unexpected error: " + ex.getMessage());
        }

        return healthCheckRepository.save(check);
    }
}