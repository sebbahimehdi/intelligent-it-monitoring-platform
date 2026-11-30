
package com.itmonitoring.monitoring.controller;

import com.itmonitoring.monitoring.entity.Log;
import com.itmonitoring.monitoring.service.LogService;
import com.itmonitoring.monitoring.service.NetworkEventPublishFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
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

    @ExceptionHandler(NetworkEventPublishFailedException.class)
    public ResponseEntity<ProblemDetail> handlePublishFailure(NetworkEventPublishFailedException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage());
        problem.setProperty("savedLogId", exception.getSavedLogId());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(problem);
    }
}
