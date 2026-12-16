package com.itmonitoring.remediationservice;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RemediationService {

    private final ActionLogRepository logs;
    private final ActionSettingRepository settings;
    private final ActionExecutor executor;
    private final boolean killSwitch;
    private final List<String> protectedDevices;

    public RemediationService(ActionLogRepository logs, ActionSettingRepository settings,
                              ActionExecutor executor,
                              @Value("${remediation.kill-switch:false}") boolean killSwitch,
                              @Value("${remediation.protected-devices:}") List<String> protectedDevices) {
        this.logs = logs;
        this.settings = settings;
        this.executor = executor;
        this.killSwitch = killSwitch;
        this.protectedDevices = protectedDevices;
    }

    public ActionLogEntity handle(Decision d) {
        String action = d.action() == null ? "NONE" : d.action();
        ActionLogEntity entry = new ActionLogEntity(d.incidentId(), d.device(), d.event(), action, d.diagnosis());

        if ("NONE".equals(action)) {
            entry.setStatus("NO_ACTION", "No action proposed");
        } else if (killSwitch) {
            entry.setStatus("BLOCKED", "Kill switch is on");
        } else if (protectedDevices.contains(d.device())) {
            entry.setStatus("BLOCKED", "Protected device");
        } else {
            ActionSettingEntity setting = settings.findById(action).orElse(null);
            String mode = setting == null ? "OFF" : setting.mode();
            switch (mode) {
                case "AUTO" -> {
                    Instant since = Instant.now().minusSeconds(setting.cooldownSeconds());
                    if (logs.existsByDeviceAndActionAndStatusAndUpdatedAtAfter(d.device(), action, "EXECUTED", since)) {
                        entry.setStatus("COOLDOWN", "Already executed recently on this device");
                    } else {
                        run(entry);
                    }
                }
                case "APPROVAL" -> entry.setStatus("PENDING_APPROVAL", "Waiting for the admin");
                default -> entry.setStatus("DISABLED", "This action is turned off");
            }
        }
        return logs.save(entry);
    }

    public Optional<ActionLogEntity> approve(Long id) {
        return logs.findById(id)
                .filter(e -> "PENDING_APPROVAL".equals(e.status()))
                .map(e -> {
                    run(e);
                    return logs.save(e);
                });
    }

    public Optional<ActionLogEntity> reject(Long id) {
        return logs.findById(id)
                .filter(e -> "PENDING_APPROVAL".equals(e.status()))
                .map(e -> {
                    e.setStatus("REJECTED", "Rejected by the admin");
                    return logs.save(e);
                });
    }

    public List<ActionView> all() {
        return logs.findAllByOrderByCreatedAtDesc().stream().map(ActionLogEntity::toView).toList();
    }

    private void run(ActionLogEntity e) {
        try {
            e.setStatus("EXECUTED", executor.execute(e.action(), e.device()));
        } catch (RuntimeException ex) {
            e.setStatus("FAILED", String.valueOf(ex.getMessage()));
        }
    }
}