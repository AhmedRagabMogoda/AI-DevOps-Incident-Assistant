-- Phase 4: notification delivery audit log.

CREATE TABLE notifications (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id   UUID NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
    channel       VARCHAR(20) NOT NULL,
    status        VARCHAR(20) NOT NULL,
    error_message TEXT,
    sent_at       TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_notifications_incident ON notifications (incident_id);
