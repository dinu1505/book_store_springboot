
package com.bookhaven.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookhaven.model.Complaint;
import com.bookhaven.model.Users;
import com.bookhaven.repository.ComplaintRepository;
import com.bookhaven.repository.UserRepository;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {

        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    // Submit a new complaint
    public Complaint submitComplaint(
            Long userId,
            String subject,
            String description) {

        if (subject == null || subject.trim().isEmpty()) {
            throw new RuntimeException(
                    "Please enter a complaint subject!");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new RuntimeException(
                    "Please enter your complaint description!");
        }

        Users user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        Complaint complaint = new Complaint();

        complaint.setUser(user);
        complaint.setSubject(subject.trim());
        complaint.setDescription(description.trim());
        complaint.setStatus("OPEN");

        return complaintRepository.save(complaint);
    }

    // Get complaints belonging to one customer
    public List<Complaint> getCustomerComplaints(Long userId) {

        return complaintRepository
                .findByUser_IdOrderByCreatedAtDesc(userId);
    }

    // Get all complaints for administrators
    public List<Complaint> getAllComplaints() {

        return complaintRepository
                .findAllByOrderByCreatedAtDesc();
    }

    // Search complaints by ID, customer name, email, subject or description
    public List<Complaint> searchComplaints(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllComplaints();
        }

        String search = keyword.trim().toLowerCase();

        return getAllComplaints().stream()
                .filter(complaint -> {

                    boolean matchesId =
                            String.valueOf(complaint.getId())
                                    .contains(search);

                    boolean matchesSubject =
                            complaint.getSubject() != null &&
                            complaint.getSubject()
                                    .toLowerCase().contains(search);

                    boolean matchesDescription =
                            complaint.getDescription() != null &&
                            complaint.getDescription()
                                    .toLowerCase().contains(search);

                    boolean matchesCustomerName =
                            complaint.getUser() != null &&
                            complaint.getUser().getName() != null &&
                            complaint.getUser().getName()
                                    .toLowerCase().contains(search);

                    boolean matchesCustomerEmail =
                            complaint.getUser() != null &&
                            complaint.getUser().getEmail() != null &&
                            complaint.getUser().getEmail()
                                    .toLowerCase().contains(search);

                    return matchesId ||
                           matchesSubject ||
                           matchesDescription ||
                           matchesCustomerName ||
                           matchesCustomerEmail;
                })
                .collect(Collectors.toList());
    }

    // Get one complaint
    public Complaint getComplaintById(Long complaintId) {

        return complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                    new RuntimeException("Complaint not found!"));
    }

    // Update complaint status and administrator response
    @Transactional
    public Complaint updateComplaint(
            Long complaintId,
            String status,
            String adminResponse,
            String adminEmail) {

        if (status == null ||
                !List.of("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED")
                    .contains(status)) {

            throw new RuntimeException(
                    "Invalid complaint status!");
        }

        Complaint complaint = getComplaintById(complaintId);

        complaint.setStatus(status);

        complaint.setAdminResponse(
                adminResponse == null ? null : adminResponse.trim()
        );

        Complaint updatedComplaint =
                complaintRepository.save(complaint);

        auditLogService.logAction(
                "COMPLAINT_UPDATED",
                adminEmail,
                "Updated complaint ID: " + complaintId
                + " | Status: " + status
        );

        return updatedComplaint;
    }
}
