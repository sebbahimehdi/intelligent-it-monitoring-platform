package com.itmonitoring.notificationservice.service;

import com.itmonitoring.notificationservice.dto.IncidentNotificationEvent;
import com.itmonitoring.notificationservice.dto.NotificationResponse;
import com.itmonitoring.notificationservice.entity.NotificationEntity;
import com.itmonitoring.notificationservice.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public boolean process(IncidentNotificationEvent event) {
        validate(event);
        if (repository.existsByEventIdOrIncidentId(event.eventId(), event.incidentId())) {
            return false;
        }
        repository.save(NotificationEntity.from(event));
        return true;
    }

    public Page<NotificationResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(NotificationEntity::toResponse);
    }

    public NotificationResponse findById(long id) {
        return repository.findById(id)
                .map(NotificationEntity::toResponse)
                .orElseThrow(() -> new NotificationNotFoundException(id));
    }

    @Transactional
    public NotificationResponse markRead(long id) {
        NotificationEntity notification = repository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException(id));
        notification.markRead(Instant.now());
        return notification.toResponse();
    }

    public long unreadCount() {
        return repository.countByReadFalse();
    }

    private void validate(IncidentNotificationEvent event) {
        if (event == null || !event.isValid()) {
            throw new IllegalArgumentException("Incident notification event does not match the event contract");
        }
        if (event.device().length() > 100 || event.event().length() > 100 || event.severity().length() > 20) {
            throw new IllegalArgumentException("Incident notification fields exceed their maximum lengths");
        }
    }
}
