package com.pulsewatch.api.repository;

import com.pulsewatch.api.entity.Alert;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, UUID> {
}
