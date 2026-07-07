package com.ahmed.devopsassistant.module.logingestion.service;

import com.ahmed.devopsassistant.module.incident.dto.IncidentResponse;
import com.ahmed.devopsassistant.module.logingestion.dto.LogEntryRequest;
import java.util.Optional;

public interface LogIngestionService {

    /** Returns the created Incident if this log entry triggered detection, empty otherwise. */
    Optional<IncidentResponse> ingest(LogEntryRequest entry);
}
