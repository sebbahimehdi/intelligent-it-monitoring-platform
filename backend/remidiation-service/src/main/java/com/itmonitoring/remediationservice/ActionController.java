package com.itmonitoring.remediationservice;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/actions")
public class ActionController {

    private final RemediationService service;

    public ActionController(RemediationService service) {
        this.service = service;
    }

    @GetMapping
    public List<ActionView> list() {
        return service.all();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ActionView> approve(@PathVariable Long id) {
        return service.approve(id).map(e -> ResponseEntity.ok(e.toView()))
                .orElse(ResponseEntity.status(409).build());
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ActionView> reject(@PathVariable Long id) {
        return service.reject(id).map(e -> ResponseEntity.ok(e.toView()))
                .orElse(ResponseEntity.status(409).build());
    }
}