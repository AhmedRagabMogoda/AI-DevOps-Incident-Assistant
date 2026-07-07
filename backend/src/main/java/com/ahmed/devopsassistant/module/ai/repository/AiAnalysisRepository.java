package com.ahmed.devopsassistant.module.ai.repository;

import com.ahmed.devopsassistant.module.ai.entity.AiAnalysis;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiAnalysisRepository extends JpaRepository<AiAnalysis, UUID> {

    Optional<AiAnalysis> findByIncidentId(UUID incidentId);
}
