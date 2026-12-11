package com.itmonitoring.aiagentservice;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;

@Component
public class DecisionStore {

    private final List<Decision> decisions = new CopyOnWriteArrayList<>();

    public void add(Decision decision) {
        decisions.add(decision);
    }

    public List<Decision> all() {
        return List.copyOf(decisions);
    }
}