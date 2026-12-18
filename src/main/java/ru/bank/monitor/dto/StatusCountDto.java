package ru.bank.monitor.dto;

public record StatusCountDto(
        String status,
        long count
) {
}