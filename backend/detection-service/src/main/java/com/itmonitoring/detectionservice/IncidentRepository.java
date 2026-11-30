package com.itmonitoring.detectionservice;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<IncidentEntity, Long> {

    List<IncidentEntity> findAllByOrderByOpenedAtDesc();
}