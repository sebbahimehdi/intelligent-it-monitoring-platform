
package com.itmonitoring.monitoring.repository;

import com.itmonitoring.monitoring.entity.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogRepository extends JpaRepository<Log, Long> {
}
