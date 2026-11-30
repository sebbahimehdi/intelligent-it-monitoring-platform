
package com.itmonitoring.monitoring.controller;

import com.itmonitoring.monitoring.entity.Log;
import com.itmonitoring.monitoring.service.LogService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    // Receive and save a new log
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Log createLog(@RequestBody Log log) {
        return logService.saveLog(log);
    }

    // Retrieve all logs
    @GetMapping
    public List<Log> getAllLogs() {
        return logService.getAllLogs();
    }

    // Retrieve a log by ID
    @GetMapping("/{id}")
    public Log getLogById(@PathVariable Long id) {
        return logService.getLogById(id);
    }
}
