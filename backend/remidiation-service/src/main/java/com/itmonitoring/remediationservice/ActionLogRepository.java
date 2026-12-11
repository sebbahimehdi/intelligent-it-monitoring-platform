package com.itmonitoring.remediationservice;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionLogRepository extends JpaRepository<ActionLogEntity, Long> {

    List<ActionLogEntity> findAllByOrderByCreatedAtDesc();

    boolean existsByDeviceAndActionAndStatusAndUpdatedAtAfter(String device, String action,
                                                              String status, Instant after);
}