package com.itmonitoring.detectionservice;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;

@Component
public class IncidentStore {

    private final List<Incident> incidents = new CopyOnWriteArrayList<>();

    public void add(Incident incident) {
        incidents.add(incident);
    }

    public List<Incident> all() {
        return List.copyOf(incidents);
    }
}
