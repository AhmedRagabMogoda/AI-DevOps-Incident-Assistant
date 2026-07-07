package com.ahmed.devopsassistant.module.notification.repository;

import com.ahmed.devopsassistant.module.notification.entity.Notification;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
}
