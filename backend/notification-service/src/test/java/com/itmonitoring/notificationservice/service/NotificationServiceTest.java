package com.itmonitoring.notificationservice.service;

import com.itmonitoring.notificationservice.dto.IncidentNotificationEvent;
import com.itmonitoring.notificationservice.repository.NotificationRepository;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    private final NotificationRepository repository = mock(NotificationRepository.class);
    private final NotificationService service = new NotificationService(repository);

    @Test
    void persistsNewEventAndTreatsExistingIncidentAsDuplicate() {
        var event = event("INFO");
        when(repository.existsByEventIdOrIncidentId(event.eventId(), event.incidentId())).thenReturn(false, true);

        assertTrue(service.process(event));
        assertFalse(service.process(event));
        verify(repository, times(1)).save(any());
    }

    @Test
    void rejectsUnsupportedSeverity() {
        assertThrows(IllegalArgumentException.class, () -> service.process(event("SEVERE")));
        verifyNoInteractions(repository);
    }

    private IncidentNotificationEvent event(String severity) {
        return new IncidentNotificationEvent(UUID.randomUUID(), 4L, "Router-1", "INTERFACE_DOWN",
                severity, "uplink down", "2026-12-04T10:15:30Z");
    }
}
