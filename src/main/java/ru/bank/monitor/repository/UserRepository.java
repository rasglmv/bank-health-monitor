package ru.bank.monitor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bank.monitor.domain.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}