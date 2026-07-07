package com.ahmed.devopsassistant.module.ai.entity;

import com.ahmed.devopsassistant.module.incident.entity.Incident;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * AI analysis results for a single incident. Kept as its own table (1:1
 * with Incident) rather than columns on Incident itself — the AI subsystem
 * can fail, retry, or be swapped for a different model provider entirely
 * independent of the incident's own lifecycle.
 *
 * A row is created with status PENDING at incident-creation time (see
 * IncidentServiceImpl) so the incident detail view has something to show
 * immediately, then updated to COMPLETED/FAILED once analysis finishes.
 */
@Entity
@Table(name = "ai_analysis")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiAnalysis {

    @Id
    @GeneratedValue
    @Column(updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false, unique = true)
    private Incident incident;

    @Column(name = "root_cause", columnDefinition = "TEXT")
    private String rootCause;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "suggested_solution", columnDefinition = "TEXT")
    private String suggestedSolution;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    private String classification;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_status", nullable = false, length = 20)
    private AiStatus aiStatus;

    @Column(name = "analyzed_at")
    private Instant analyzedAt;
}
