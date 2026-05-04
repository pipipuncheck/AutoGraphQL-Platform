package org.example.loggingservice.repository;

import org.example.loggingservice.model.MetadataLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MetadataLogRepository extends JpaRepository<MetadataLog, Long> {
}
