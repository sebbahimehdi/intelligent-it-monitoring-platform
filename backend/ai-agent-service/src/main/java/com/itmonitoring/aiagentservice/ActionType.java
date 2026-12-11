package com.itmonitoring.aiagentservice;

public enum ActionType {
    BLOCK_IP(Risk.LOW),
    RESET_PORT(Risk.HIGH),
    RESTART_INTERFACE(Risk.HIGH),
    ISOLATE_DEVICE(Risk.HIGH),
    NONE(Risk.NONE);

    public enum Risk { NONE, LOW, HIGH }

    private final Risk risk;

    ActionType(Risk risk) {
        this.risk = risk;
    }

    public Risk risk() {
        return risk;
    }

    public static ActionType fromModel(String value) {
        if (value == null) {
            return NONE;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return NONE;
        }
    }
}