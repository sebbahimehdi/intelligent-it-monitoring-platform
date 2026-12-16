package com.itmonitoring.remediationservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "action_settings")
public class ActionSettingEntity {

    @Id
    private String action;

    private String mode;

    @Column(name = "cooldown_seconds")
    private int cooldownSeconds;

    protected ActionSettingEntity() {
    }

    public String mode() {
        return mode;
    }

    public int cooldownSeconds() {
        return cooldownSeconds;
    }
}