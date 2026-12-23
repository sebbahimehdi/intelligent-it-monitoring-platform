package com.itmonitoring.remediationservice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class DecisionListenerTest {

    @Test
    void propagatesPersistenceFailuresSoKafkaCanRetry() {
        RemediationService service = mock(RemediationService.class);
        doThrow(new IllegalStateException("database unavailable")).when(service).handle(any(Decision.class));
        DecisionListener listener = new DecisionListener(service);

        assertThrows(IllegalStateException.class, () -> listener.onMessage("""
                {"incidentId":17,"device":"sw1","event":"PORT_DOWN",
                 "diagnosis":"Single port failure","action":"RESET_PORT","status":"AUTO_APPROVED"}
                """));
    }

    @Test
    void discardsMalformedMessagesWithoutCallingTheService() {
        RemediationService service = mock(RemediationService.class);
        DecisionListener listener = new DecisionListener(service);

        listener.onMessage("not-json");

        verifyNoInteractions(service);
    }
}
