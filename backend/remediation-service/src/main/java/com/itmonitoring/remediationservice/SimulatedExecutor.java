package com.itmonitoring.remediationservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SimulatedExecutor implements ActionExecutor {

    private static final Logger log = LoggerFactory.getLogger(SimulatedExecutor.class);

    @Override
    public String execute(String action, String device) {
        log.warn("SIMULATED {} on {}", action, device);
        return "Simulated " + action + " on " + device;
    }
}