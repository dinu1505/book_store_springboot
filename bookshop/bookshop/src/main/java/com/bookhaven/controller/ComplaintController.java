
package com.bookhaven.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookhaven.model.Users;
import com.bookhaven.service.ComplaintService;
import com.bookhaven.service.UserService;

@Controller
public class ComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;

    public ComplaintController(
            ComplaintService complaintService,
            UserService userService) {

        this.complaintService = complaintService;
        this.userService = userService;
    }

    // Display customer's complaints
    @GetMapping("/complaints")
    public String myComplaints(
            Principal principal,
            Model model) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        model.addAttribute(
                "complaints",
                complaintService.getCustomerComplaints(user.getId())
        );

        return "complaints/list";
    }

    // Display complaint submission form
    @GetMapping("/complaints/new")
    public String showComplaintForm() {

        return "complaints/create";
    }

    // Submit complaint
    @PostMapping("/complaints/submit")
    public String submitComplaint(
            Principal principal,
            @org.springframework.web.bind.annotation.RequestParam String subject,
            @org.springframework.web.bind.annotation.RequestParam String description,
            RedirectAttributes redirectAttributes) {

        try {

            Users user = userService.getUserByEmail(principal.getName())
                    .orElseThrow(() ->
                        new RuntimeException("Customer not found!"));

            complaintService.submitComplaint(
                    user.getId(),
                    subject,
                    description
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your complaint has been submitted successfully!"
            );

            return "redirect:/complaints";

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            return "redirect:/complaints/new";
        }
    }

    // View individual complaint
    @GetMapping("/complaints/{id}")
    public String viewComplaint(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        var complaint = complaintService.getComplaintById(id);

        // Customers can only view their own complaints
        if (!complaint.getUser().getId().equals(user.getId())) {
            return "redirect:/complaints";
        }

        model.addAttribute("complaint", complaint);

        return "complaints/details";
    }
}
