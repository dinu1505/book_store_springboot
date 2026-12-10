
package com.bookhaven.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookhaven.service.UserService;
import com.bookhaven.repository.UserRepository;
import com.bookhaven.service.AuditLogService;

@Controller
public class SuperAdminController {

	private final UserService userService;
	private final UserRepository userRepository;
	private final AuditLogService auditLogService;

	public SuperAdminController(
	        UserService userService,
	        UserRepository userRepository,
	        AuditLogService auditLogService) {

	    this.userService = userService;
	    this.userRepository = userRepository;
	    this.auditLogService = auditLogService;
	}
	
	// SUPER_ADMIN Dashboard
	@GetMapping("/super-admin/dashboard")
	public String dashboard(Model model) {

	    long totalUsers = userRepository.count();

	    long totalAdmins = userRepository.findAll().stream()
	            .filter(user -> "ADMIN".equalsIgnoreCase(user.getRole()))
	            .count();

	    long totalCustomers = userRepository.findAll().stream()
	            .filter(user -> "CUSTOMER".equalsIgnoreCase(user.getRole()))
	            .count();

	    long totalSuperAdmins = userRepository.findAll().stream()
	            .filter(user -> "SUPER_ADMIN".equalsIgnoreCase(user.getRole()))
	            .count();

	    model.addAttribute("totalUsers", totalUsers);
	    model.addAttribute("totalAdmins", totalAdmins);
	    model.addAttribute("totalCustomers", totalCustomers);
	    model.addAttribute("totalSuperAdmins", totalSuperAdmins);

	    return "super-admin/dashboard";
	}

    // SUPER_ADMIN User Management
    @GetMapping("/super-admin/users")
    public String manageUsers(
            @RequestParam(required = false) String keyword,
            Authentication authentication,
            Model model) {

        model.addAttribute("users", userService.searchUsers(keyword));
        model.addAttribute("keyword", keyword);

        // Current logged-in SUPER_ADMIN email
        model.addAttribute("currentUserEmail", authentication.getName());

        return "super-admin/users";
    }

    // Change user role
    @PostMapping("/super-admin/users/{id}/change-role")
    public String changeUserRole(
            @PathVariable Long id,
            @RequestParam String role,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            userService.changeUserRole(
                    id,
                    role,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "User role updated successfully!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/super-admin/users";
    }
    
    // Delete a customer account
    @PostMapping("/super-admin/users/{id}/delete")
    public String deleteUser(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            userService.deleteCustomer(id, authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Customer account deleted successfully!");

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/super-admin/users";
    }
    

@PostMapping("/super-admin/users/{id}/suspend")
public String suspendUser(
        @PathVariable Long id,
        @RequestParam String reason,
        Authentication authentication,
        RedirectAttributes redirectAttributes) {

    try {
        userService.suspendUser(
                id,
                reason,
                authentication.getName()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "User account suspended successfully!"
        );

    } catch (RuntimeException e) {
        redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
        );
    }

    return "redirect:/super-admin/users";
}


@PostMapping("/super-admin/users/{id}/unsuspend")
public String unsuspendUser(
        @PathVariable Long id,
        Authentication authentication,
        RedirectAttributes redirectAttributes) {

    try {
        userService.unsuspendUser(
                id,
                authentication.getName()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "User account unsuspended successfully!"
        );

    } catch (RuntimeException e) {
        redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
        );
    }

    return "redirect:/super-admin/users";
}


// SUPER_ADMIN Role Management

@GetMapping("/super-admin/roles")
public String manageRoles(Model model) {

    long totalCustomers = userRepository.findAll().stream()
            .filter(user -> "CUSTOMER".equalsIgnoreCase(user.getRole()))
            .count();

    long totalAdmins = userRepository.findAll().stream()
            .filter(user -> "ADMIN".equalsIgnoreCase(user.getRole()))
            .count();

    long totalSuperAdmins = userRepository.findAll().stream()
            .filter(user -> "SUPER_ADMIN".equalsIgnoreCase(user.getRole()))
            .count();

    model.addAttribute("totalCustomers", totalCustomers);
    model.addAttribute("totalAdmins", totalAdmins);
    model.addAttribute("totalSuperAdmins", totalSuperAdmins);

    // Get role change history
    model.addAttribute(
            "roleChangeHistory",
            auditLogService.getRoleChangeHistory()
    );

    return "super-admin/roles";
}

}
