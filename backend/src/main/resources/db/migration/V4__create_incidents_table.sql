-- Phase 3: core incident records.

CREATE TABLE incidents (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    service_id        UUID NOT NULL REFERENCES services(id),
    title             VARCHAR(500) NOT NULL,
    severity          VARCHAR(20)  NOT NULL,
    status            VARCHAR(20)  NOT NULL,
    raw_log_excerpt   TEXT,
    error_type        VARCHAR(255),
    occurrence_count  INT NOT NULL DEFAULT 1,
    acknowledged_by   UUID REFERENCES users(id),
    resolved_by       UUID REFERENCES users(id),
    detected_at       TIMESTAMP NOT NULL,
    acknowledged_at   TIMESTAMP,
    resolved_at       TIMESTAMP,
    created_at        TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_incidents_severity_status ON incidents (severity, status);
CREATE INDEX idx_incidents_service_detected ON incidents (service_id, detected_at DESC);
CREATE INDEX idx_incidents_status_detected ON incidents (status, detected_at);
