package com.bookhaven.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.bookhaven.model.AuditLog;
import com.bookhaven.service.AuditLogService;

@Controller
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping("/super-admin/audit-logs")
    public String viewAuditLogs(

            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        // Number of records displayed per page
        int pageSize = 10;

        // Prevent negative page numbers
        if (page < 0) {
            page = 0;
        }

        Pageable pageable = PageRequest.of(page, pageSize);

        Page<AuditLog> auditLogs;

        // Filter by date range
        if (startDate != null && !startDate.isBlank()
                && endDate != null && !endDate.isBlank()) {

            try {
                LocalDate start = LocalDate.parse(startDate);
                LocalDate end = LocalDate.parse(endDate);

                if (end.isBefore(start)) {

                    auditLogs = Page.empty(pageable);

                    model.addAttribute("errorMessage",
                            "End date cannot be earlier than start date!");

                } else {

                    LocalDateTime startDateTime = start.atStartOfDay();

                    LocalDateTime endDateTime = end.plusDays(1)
                            .atStartOfDay().minusNanos(1);

                    auditLogs = auditLogService.searchByDateRange(
                            startDateTime, endDateTime, pageable);
                }

            } catch (DateTimeParseException e) {

                auditLogs = Page.empty(pageable);

                model.addAttribute("errorMessage",
                        "Please enter valid dates!");
            }

        }

        // Search by administrator email
        else if (keyword != null && !keyword.trim().isEmpty()) {

            auditLogs = auditLogService.searchByPerformedBy(
                    keyword.trim(), pageable);
        }

        // Filter by action
        else if (action != null && !action.trim().isEmpty()) {

            auditLogs = auditLogService.searchByAction(
                    action.trim(), pageable);
        }

        // Display all audit records
        else {

            auditLogs = auditLogService.getAllAuditLogs(pageable);
        }

        // Send pagination information to HTML
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", auditLogs.getTotalPages());
        model.addAttribute("totalItems", auditLogs.getTotalElements());

        // Preserve filter values
        model.addAttribute("keyword", keyword);
        model.addAttribute("action", action);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "super-admin/audit-logs";
    }
    
    @GetMapping("/super-admin/audit-logs/{id}")
    public String viewAuditLogDetails(
            @PathVariable Long id,
            Model model) {

        AuditLog auditLog = auditLogService.getAuditLogById(id);

        model.addAttribute("auditLog", auditLog);

        return "super-admin/log-details";
    }

 // Export audit logs as CSV
    @GetMapping("/super-admin/audit-logs/export")
    public void exportAuditLogs(

            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,

            HttpServletResponse response) throws IOException {

        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;

        // Validate and convert date filters
        if (startDate != null && !startDate.isBlank()
                && endDate != null && !endDate.isBlank()) {

            try {
                LocalDate start = LocalDate.parse(startDate);
                LocalDate end = LocalDate.parse(endDate);

                if (end.isBefore(start)) {
                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "End date cannot be earlier than start date.");
                    return;
                }

                startDateTime = start.atStartOfDay();

                endDateTime = end.plusDays(1)
                        .atStartOfDay().minusNanos(1);

            } catch (DateTimeParseException e) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid date format.");
                return;
            }
        }

        // Get matching audit records
        List<AuditLog> logs = auditLogService
                .getAllAuditLogsForExport(
                        keyword, action, startDateTime, endDateTime);

        // Set download response headers
        response.setContentType("text/csv; charset=UTF-8");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=bookhaven_audit_logs.csv");

        // Use ONLY the writer for the entire response
        java.io.PrintWriter writer = new java.io.PrintWriter(
                response.getOutputStream(), true,
                StandardCharsets.UTF_8);

        // UTF-8 BOM for Excel compatibility
        writer.write('\uFEFF');

        // CSV headings
        writer.println("ID,Action,Performed By,Details,Date & Time");

        // Export records
        for (AuditLog log : logs) {

            writer.println(
                    csvValue(log.getId()) + ","
                    + csvValue(log.getAction()) + ","
                    + csvValue(log.getPerformedBy()) + ","
                    + csvValue(log.getDetails()) + ","
                    + csvValue(log.getActionDate()));
        }

        writer.flush();
    }
 // Escape CSV values safely
    private String csvValue(Object value) {

        if (value == null) {
            return "\"\"";
        }

        String text = value.toString();

        // Escape double quotation marks
        text = text.replace("\"", "\"\"");

        // Wrap value in quotation marks
        return "\"" + text + "\"";
    }
}