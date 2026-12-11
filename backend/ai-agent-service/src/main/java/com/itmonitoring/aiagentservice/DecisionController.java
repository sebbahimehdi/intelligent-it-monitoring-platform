package com.itmonitoring.aiagentservice;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DecisionController {

    private final DecisionStore store;

    public DecisionController(DecisionStore store) {
        this.store = store;
    }

    @GetMapping("/decisions")
    public List<Decision> decisions() {
        return store.all();
    }
}