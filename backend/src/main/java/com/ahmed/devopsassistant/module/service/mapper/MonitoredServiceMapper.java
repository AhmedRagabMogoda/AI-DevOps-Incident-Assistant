package com.ahmed.devopsassistant.module.service.mapper;

import com.ahmed.devopsassistant.module.service.dto.MonitoredServiceResponse;
import com.ahmed.devopsassistant.module.service.entity.MonitoredService;
import org.springframework.stereotype.Component;

/**
 * Hand-written mapper (not MapStruct/codegen). For a mapping this small and
 * stable, an explicit method is just as clean as generated code and keeps
 * the build free of annotation-processor configuration to get wrong.
 */
@Component
public class MonitoredServiceMapper {

    public MonitoredServiceResponse toResponse(MonitoredService entity) {
        return new MonitoredServiceResponse(
                entity.getId(),
                entity.getName(),
                entity.getEnvironment(),
                entity.getCreatedAt());
    }
}
