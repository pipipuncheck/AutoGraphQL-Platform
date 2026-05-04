package org.example.loggingservice.repository;

import org.example.loggingservice.model.UserRegisterLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRegisterLogRepository extends JpaRepository<UserRegisterLog, Long> {
}
