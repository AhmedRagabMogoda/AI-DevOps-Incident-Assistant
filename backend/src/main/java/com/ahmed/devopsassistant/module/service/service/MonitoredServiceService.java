package com.ahmed.devopsassistant.module.service.service;

import com.ahmed.devopsassistant.module.service.dto.MonitoredServiceCreateRequest;
import com.ahmed.devopsassistant.module.service.dto.MonitoredServiceResponse;
import java.util.List;

public interface MonitoredServiceService {

    MonitoredServiceResponse create(MonitoredServiceCreateRequest request);

    List<MonitoredServiceResponse> listAll();
}
