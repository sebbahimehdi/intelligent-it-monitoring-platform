package com.itmonitoring.notificationservice.repository;

import com.itmonitoring.notificationservice.entity.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    boolean existsByEventIdOrIncidentId(UUID eventId, Long incidentId);

    long countByReadFalse();
}
