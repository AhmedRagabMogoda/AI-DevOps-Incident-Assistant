package com.ahmed.devopsassistant.module.notification.controller;

import com.ahmed.devopsassistant.common.response.ApiResponse;
import com.ahmed.devopsassistant.common.response.PageResponse;
import com.ahmed.devopsassistant.module.notification.dto.NotificationResponse;
import com.ahmed.devopsassistant.module.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Email notification delivery history")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "List notification delivery history", description = "Paginated, newest first")
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> listAll(
            @PageableDefault(size = 20, sort = "sentAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.listAll(pageable)));
    }
}
