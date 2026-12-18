package ru.bank.monitor.domain;

public enum HealthStatus {
    UP,
    DOWN,
    OUT_OF_SERVICE,
    TIMEOUT,
    CONNECTION_ERROR,
    HTTP_ERROR,
    INVALID_RESPONSE
}
