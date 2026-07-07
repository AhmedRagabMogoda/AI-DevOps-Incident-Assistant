-- Phase 4: AI analysis results, 1:1 with incidents.

CREATE TABLE ai_analysis (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id         UUID NOT NULL UNIQUE REFERENCES incidents(id) ON DELETE CASCADE,
    root_cause          TEXT,
    summary             TEXT,
    suggested_solution  TEXT,
    confidence_score    DOUBLE PRECISION,
    classification      VARCHAR(100),
    ai_status           VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    analyzed_at         TIMESTAMP
);
