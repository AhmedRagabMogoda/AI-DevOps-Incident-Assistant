package com.ahmed.devopsassistant.module.service.service;

import com.ahmed.devopsassistant.common.exception.ServiceAlreadyExistsException;
import com.ahmed.devopsassistant.module.service.dto.MonitoredServiceCreateRequest;
import com.ahmed.devopsassistant.module.service.dto.MonitoredServiceResponse;
import com.ahmed.devopsassistant.module.service.entity.MonitoredService;
import com.ahmed.devopsassistant.module.service.mapper.MonitoredServiceMapper;
import com.ahmed.devopsassistant.module.service.repository.MonitoredServiceRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MonitoredServiceServiceImpl implements MonitoredServiceService {

    private final MonitoredServiceRepository repository;
    private final MonitoredServiceMapper mapper;

    @Override
    @Transactional
    public MonitoredServiceResponse create(MonitoredServiceCreateRequest request) {
        if (repository.existsByName(request.name())) {
            throw new ServiceAlreadyExistsException(request.name());
        }

        MonitoredService entity = MonitoredService.builder()
                .name(request.name())
                .environment(request.environment())
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public List<MonitoredServiceResponse> listAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }
}
