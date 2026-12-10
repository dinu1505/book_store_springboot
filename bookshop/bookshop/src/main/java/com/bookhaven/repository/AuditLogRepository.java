
package com.bookhaven.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bookhaven.model.AuditLog;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Get all audit records, newest first
    List<AuditLog> findAllByOrderByActionDateDesc();

    // Search by administrator email
    List<AuditLog> findByPerformedByContainingIgnoreCaseOrderByActionDateDesc(
            String performedBy);

    // Search by action type
    List<AuditLog> findByActionContainingIgnoreCaseOrderByActionDateDesc(
            String action);

    // Search between two dates
    List<AuditLog> findByActionDateBetweenOrderByActionDateDesc(
            LocalDateTime startDate,
            LocalDateTime endDate);
 // Get all audit records with pagination
    Page<AuditLog> findAllByOrderByActionDateDesc(Pageable pageable);

    // Search by administrator email with pagination
    Page<AuditLog> findByPerformedByContainingIgnoreCaseOrderByActionDateDesc(
            String performedBy, Pageable pageable);

    // Search by action type with pagination
    Page<AuditLog> findByActionContainingIgnoreCaseOrderByActionDateDesc(
            String action, Pageable pageable);

    // Search between two dates with pagination
    Page<AuditLog> findByActionDateBetweenOrderByActionDateDesc(
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable);
}
