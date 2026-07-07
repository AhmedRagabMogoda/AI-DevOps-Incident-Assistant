package com.ahmed.devopsassistant.module.incident.repository;

import com.ahmed.devopsassistant.module.incident.entity.Incident;
import com.ahmed.devopsassistant.module.incident.entity.IncidentStatus;
import com.ahmed.devopsassistant.module.incident.entity.Severity;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * JpaSpecificationExecutor gives us dynamic, composable filtering
 * (severity/status/service/date range/search) without a combinatorial
 * explosion of derived query methods — see IncidentSpecifications.
 *
 * Phase 5 additions support the dashboard summary endpoint. The day-by-day
 * trend is grouped in the service layer rather than via a DB-specific
 * date-truncation function, trading a bit of query efficiency for
 * portability — reasonable at this data volume; a materialized view or
 * native query would be the next step at real production scale.
 */
public interface IncidentRepository extends JpaRepository<Incident, UUID>, JpaSpecificationExecutor<Incident> {

    long countBySeverityAndStatusNot(Severity severity, IncidentStatus status);

    List<Incident> findTop5ByOrderByDetectedAtDesc();

    @Query("SELECT i.severity, COUNT(i) FROM Incident i GROUP BY i.severity")
    List<Object[]> countGroupedBySeverity();

    @Query("SELECT i.status, COUNT(i) FROM Incident i GROUP BY i.status")
    List<Object[]> countGroupedByStatus();

    @Query("SELECT i.detectedAt FROM Incident i WHERE i.detectedAt >= :since")
    List<Instant> findDetectedAtSince(@Param("since") Instant since);
}
