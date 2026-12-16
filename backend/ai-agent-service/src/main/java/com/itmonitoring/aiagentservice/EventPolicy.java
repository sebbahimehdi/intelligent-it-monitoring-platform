package com.itmonitoring.aiagentservice;

import java.util.Map;
import java.util.Set;

public final class EventPolicy {

    private static final Map<String, Set<ActionType>> ALLOWED = Map.of(
            "PORT_DOWN", Set.of(ActionType.RESET_PORT),
            "INTERFACE_DOWN", Set.of(ActionType.RESTART_INTERFACE),
            "LINK_FLAP", Set.of(ActionType.RESTART_INTERFACE),
            "AUTH_FAILURE_BURST", Set.of(ActionType.BLOCK_IP),
            "AUTH_FAILURE", Set.of(ActionType.BLOCK_IP)
    );

    private EventPolicy() {
    }

    public static boolean isAllowed(String event, ActionType action) {
        return ALLOWED.getOrDefault(event, Set.of()).contains(action);
    }
}
