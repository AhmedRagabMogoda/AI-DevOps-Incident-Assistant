package com.ahmed.devopsassistant.module.service.repository;

import com.ahmed.devopsassistant.module.service.entity.MonitoredService;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredServiceRepository extends JpaRepository<MonitoredService, UUID> {

    Optional<MonitoredService> findByName(String name);

    boolean existsByName(String name);
}
