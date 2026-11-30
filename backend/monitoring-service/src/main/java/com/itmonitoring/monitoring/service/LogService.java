
package com.itmonitoring.monitoring.service;

import com.itmonitoring.monitoring.entity.Log;
import com.itmonitoring.monitoring.repository.LogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogService {

    private final LogRepository logRepository;

    public LogService(LogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public Log saveLog(Log log) {
        return logRepository.save(log);
    }

    public List<Log> getAllLogs() {
        return logRepository.findAll();
    }

    public Log getLogById(Long id) {
        return logRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Log not found with ID: " + id));
    }
}
