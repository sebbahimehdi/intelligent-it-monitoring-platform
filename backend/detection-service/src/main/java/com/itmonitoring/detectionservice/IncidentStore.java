package com.itmonitoring.detectionservice;

import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class IncidentStore {

    private final IncidentRepository repository;

    public IncidentStore(IncidentRepository repository) {
        this.repository = repository;
    }

    public Incident add(Incident incident) {
        return repository.save(new IncidentEntity(incident)).toIncident();
    }

    public List<Incident> all() {
        return repository.findAllByOrderByOpenedAtDesc().stream()
                .map(IncidentEntity::toIncident)
                .toList();
    }
}