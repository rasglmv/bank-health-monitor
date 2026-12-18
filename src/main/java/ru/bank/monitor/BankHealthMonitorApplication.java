package ru.bank.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BankHealthMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankHealthMonitorApplication.class, args);
    }
}