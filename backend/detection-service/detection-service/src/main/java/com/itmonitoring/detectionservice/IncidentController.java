package com.itmonitoring.detectionservice;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IncidentController {

    private final IncidentStore store;

    public IncidentController(IncidentStore store) {
        this.store = store;
    }

    @GetMapping("/incidents")
    public List<Incident> incidents() {
        return store.all();
    }
}