
package com.bookhaven.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bookhaven.model.AuditLog;
import com.bookhaven.repository.AuditLogRepository;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Save a new audit record
    public void logAction(String action, String performedBy, String details) {

        AuditLog auditLog = new AuditLog(
                action,
                performedBy,
                details,
                LocalDateTime.now()
        );

        auditLogRepository.save(auditLog);
    }

    // Get all audit records, newest first
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByActionDateDesc();
    }
    
    // Get one audit record by ID
    public AuditLog getAuditLogById(Long id) {

        return auditLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Audit log not found with ID: " + id));
    }

    // Search audit records by administrator email
    public List<AuditLog> searchByPerformedBy(String email) {
        return auditLogRepository
                .findByPerformedByContainingIgnoreCaseOrderByActionDateDesc(email);
    }

    // Search audit records by action
    public List<AuditLog> searchByAction(String action) {
        return auditLogRepository
                .findByActionContainingIgnoreCaseOrderByActionDateDesc(action);
    }

    // Search audit records between two dates
    public List<AuditLog> searchByDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return auditLogRepository
                .findByActionDateBetweenOrderByActionDateDesc(
                        startDate, endDate);
    }
 // Get all audit records with pagination
    public Page<AuditLog> getAllAuditLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByActionDateDesc(pageable);
    }

    // Search by administrator email with pagination
    public Page<AuditLog> searchByPerformedBy(
            String email, Pageable pageable) {

        return auditLogRepository
                .findByPerformedByContainingIgnoreCaseOrderByActionDateDesc(
                        email, pageable);
    }

    // Search by action with pagination
    public Page<AuditLog> searchByAction(
            String action, Pageable pageable) {

        return auditLogRepository
                .findByActionContainingIgnoreCaseOrderByActionDateDesc(
                        action, pageable);
    }

    // Search between two dates with pagination
    public Page<AuditLog> searchByDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {

        return auditLogRepository
                .findByActionDateBetweenOrderByActionDateDesc(
                        startDate, endDate, pageable);
    }
 // Get all audit records for CSV export
    public List<AuditLog> getAllAuditLogsForExport(
            String keyword,
            String action,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        // Filter by date range
        if (startDate != null && endDate != null) {
            return auditLogRepository
                    .findByActionDateBetweenOrderByActionDateDesc(
                            startDate, endDate);
        }

        // Search by administrator email
        if (keyword != null && !keyword.trim().isEmpty()) {
            return auditLogRepository
                    .findByPerformedByContainingIgnoreCaseOrderByActionDateDesc(
                            keyword.trim());
        }

        // Filter by action
        if (action != null && !action.trim().isEmpty()) {
            return auditLogRepository
                    .findByActionContainingIgnoreCaseOrderByActionDateDesc(
                            action.trim());
        }

        // Return all records
        return auditLogRepository.findAllByOrderByActionDateDesc();
    }
    

    // Get role change history, newest first
    public List<AuditLog> getRoleChangeHistory() {
        return auditLogRepository
                .findByActionContainingIgnoreCaseOrderByActionDateDesc(
                        "ROLE_CHANGED");
    }

}
