
package com.bookhaven.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookhaven.service.ComplaintService;

@Controller
public class AdminComplaintController {

    private final ComplaintService complaintService;

    public AdminComplaintController(
            ComplaintService complaintService) {

        this.complaintService = complaintService;
    }

    // Display all complaints with search
    @GetMapping("/admin/complaints")
    public String manageComplaints(
            @RequestParam(value = "keyword", required = false)
            String keyword,
            Model model) {

        model.addAttribute(
                "complaints",
                complaintService.searchComplaints(keyword)
        );

        model.addAttribute("keyword", keyword);

        return "admin/complaints";
    }

    // View individual complaint details
    @GetMapping("/admin/complaints/{id}")
    public String viewComplaint(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "complaint",
                complaintService.getComplaintById(id)
        );

        return "admin/complaint-details";
    }

    // Update complaint status and administrator response
    @PostMapping("/admin/complaints/{id}/update")
    public String updateComplaint(
            @PathVariable Long id,
            @RequestParam("status") String status,
            @RequestParam("adminResponse") String adminResponse,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            complaintService.updateComplaint(
                    id,
                    status,
                    adminResponse,
                    principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Complaint updated successfully!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/admin/complaints/" + id;
    }

}
