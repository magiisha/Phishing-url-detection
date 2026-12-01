package com.phishgaurd.phishgaurd_backend.repository;

import com.phishgaurd.phishgaurd_backend.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScanHistoryRepository extends JpaRepository<ScanHistory, Long> {
}
