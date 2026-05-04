package org.example.loggingservice.repository;

import org.example.loggingservice.model.SchemaLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SchemaLogRepository extends JpaRepository<SchemaLog, Long> {
}
