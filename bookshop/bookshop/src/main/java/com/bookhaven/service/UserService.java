
package com.bookhaven.service;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bookhaven.model.Users;
import com.bookhaven.repository.UserRepository;
import com.bookhaven.repository.OrderRepository;
import com.bookhaven.repository.CartItemRepository;
import com.bookhaven.repository.ReviewRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final ReviewRepository reviewRepository;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       OrderRepository orderRepository,
                       CartItemRepository cartItemRepository,
                       ReviewRepository reviewRepository,
                       AuditLogService auditLogService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.reviewRepository = reviewRepository;
        this.auditLogService = auditLogService;
    }

    // Register a new customer
    public Users registerUser(Users user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email is already registered!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("CUSTOMER");

        return userRepository.save(user);
    }

    // Get all users
    public List<Users> getAllUsers() {
        return userRepository.findAll();
    }


 // Search users by ID, name, or email
 public List<Users> searchUsers(String keyword) {

     if (keyword == null || keyword.trim().isEmpty()) {
         return userRepository.findAll();
     }

     String search = keyword.trim().toLowerCase();

     return userRepository.findAll().stream()
             .filter(user ->
                     String.valueOf(user.getId()).contains(search)
                     || (user.getName() != null
                         && user.getName().toLowerCase().contains(search))
                     || (user.getEmail() != null
                         && user.getEmail().toLowerCase().contains(search))
             )
             .toList();
 }

    // Get user by ID
    public Optional<Users> getUserById(Long id) {
        return userRepository.findById(id);
    }

    // Get user by email
    public Optional<Users> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Check whether an email exists
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
    
    // Change a user's role - SUPER_ADMIN only
    public Users changeUserRole(Long userId, String newRole,
            String currentSuperAdminEmail) {

    	Users user = userRepository.findById(userId)
    		.orElseThrow(() -> new RuntimeException("User account not found!"));

        if (user.getEmail().equalsIgnoreCase(currentSuperAdminEmail)) {
    	   throw new RuntimeException("You cannot change your own role!");
        }

        if ("SUPER_ADMIN".equalsIgnoreCase(user.getRole())) {
        	throw new RuntimeException("You cannot change another SUPER_ADMIN's role!");
        }

        if (newRole == null ||
        		!(newRole.equalsIgnoreCase("ADMIN") ||
        				newRole.equalsIgnoreCase("CUSTOMER"))) {

        	throw new RuntimeException("Invalid role! Only ADMIN and CUSTOMER are allowed.");
        }

        newRole = newRole.toUpperCase();

        if (newRole.equalsIgnoreCase(user.getRole())) {	
        	throw new RuntimeException("The user already has this role!");
        }

        String oldRole = user.getRole();

        user.setRole(newRole);

        Users updatedUser = userRepository.save(user);

        // Save role change in audit logs
        auditLogService.logAction(
        		"ROLE_CHANGED",
        		currentSuperAdminEmail,
        		"Changed user " + user.getEmail()
        		+ " from " + oldRole + " to " + newRole
        		);

        return updatedUser;
    }
    

    // Suspend a customer account
    public Users suspendCustomer(Long userId,
                                 String reason,
                                 String currentAdminEmail) {

        Users user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("User account not found!"));

        // Prevent suspending the currently logged-in admin
        if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new RuntimeException(
                "You cannot suspend your own account!");
        }

        // Only CUSTOMER accounts can be suspended
        if (user.getRole() == null ||
                !user.getRole().equalsIgnoreCase("CUSTOMER")) {

            throw new RuntimeException(
                "Only CUSTOMER accounts can be suspended!");
        }

        // Check whether already suspended
        if (user.isSuspended()) {
            throw new RuntimeException(
                "This customer account is already suspended!");
        }

        if (reason == null || reason.trim().isEmpty()) {
            throw new RuntimeException(
                "Please provide a suspension reason!");
        }

        // Suspend customer
        user.setSuspended(true);
        user.setSuspendedAt(LocalDateTime.now());
        user.setSuspensionReason(reason.trim());

        Users suspendedUser = userRepository.save(user);

        // Record suspension in audit logs
        auditLogService.logAction(
            "CUSTOMER_SUSPENDED",
            currentAdminEmail,
            "Suspended customer: " + user.getName()
                + " (" + user.getEmail() + ")"
                + ". Reason: " + reason
        );

        return suspendedUser;
    }


    // Unsuspend a customer account
    public Users unsuspendCustomer(Long userId,
                                   String currentAdminEmail) {

        Users user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("User account not found!"));

        // Only CUSTOMER accounts can be unsuspended
        if (user.getRole() == null ||
                !user.getRole().equalsIgnoreCase("CUSTOMER")) {

            throw new RuntimeException(
                "Only CUSTOMER accounts can be unsuspended!");
        }

        if (!user.isSuspended()) {
            throw new RuntimeException(
                "This customer account is not suspended!");
        }

        // Restore customer account
        user.setSuspended(false);
        user.setSuspendedAt(null);
        user.setSuspensionReason(null);

        Users updatedUser = userRepository.save(user);

        // Record unsuspension in audit logs
        auditLogService.logAction(
            "CUSTOMER_UNSUSPENDED",
            currentAdminEmail,
            "Unsuspended customer: " + user.getName()
                + " (" + user.getEmail() + ")"
        );

        return updatedUser;
    }
    

 // Suspend an ADMIN or CUSTOMER account (for SUPER_ADMIN)
 public Users suspendUser(Long userId, String reason, String currentAdminEmail) {

     Users user = userRepository.findById(userId)
             .orElseThrow(() ->
                 new RuntimeException("User account not found!"));

     // Prevent suspending the currently logged-in SUPER_ADMIN
     if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
         throw new RuntimeException("You cannot suspend your own account!");
     }

     // Only ADMIN and CUSTOMER accounts can be suspended
     if (user.getRole() == null ||
             (!user.getRole().equalsIgnoreCase("ADMIN") &&
              !user.getRole().equalsIgnoreCase("CUSTOMER"))) {

         throw new RuntimeException(
             "Only ADMIN and CUSTOMER accounts can be suspended!");
     }

     // Check whether already suspended
     if (user.isSuspended()) {
         throw new RuntimeException("This account is already suspended!");
     }

     // Validate reason
     if (reason == null || reason.trim().isEmpty()) {
         throw new RuntimeException("Please provide a suspension reason!");
     }

     // Suspend account
     user.setSuspended(true);
     user.setSuspendedAt(LocalDateTime.now());
     user.setSuspensionReason(reason.trim());

     Users suspendedUser = userRepository.save(user);

     // Record suspension in audit logs
     auditLogService.logAction(
         "USER_SUSPENDED",
         currentAdminEmail,
         "Suspended " + user.getRole() + ": " +
         user.getName() + " (" + user.getEmail() + ")" +
         ". Reason: " + reason.trim()
     );

     return suspendedUser;
 }


 // Unsuspend an ADMIN or CUSTOMER account (for SUPER_ADMIN)
 public Users unsuspendUser(Long userId, String currentAdminEmail) {

     Users user = userRepository.findById(userId)
             .orElseThrow(() ->
                 new RuntimeException("User account not found!"));

     // Only ADMIN and CUSTOMER accounts can be unsuspended
     if (user.getRole() == null ||
             (!user.getRole().equalsIgnoreCase("ADMIN") &&
              !user.getRole().equalsIgnoreCase("CUSTOMER"))) {

         throw new RuntimeException(
             "Only ADMIN and CUSTOMER accounts can be unsuspended!");
     }

     if (!user.isSuspended()) {
         throw new RuntimeException("This account is not suspended!");
     }

     // Restore account
     user.setSuspended(false);
     user.setSuspendedAt(null);
     user.setSuspensionReason(null);

     Users updatedUser = userRepository.save(user);

     // Record unsuspension in audit logs
     auditLogService.logAction(
         "USER_UNSUSPENDED",
         currentAdminEmail,
         "Unsuspended " + user.getRole() + ": " +
         user.getName() + " (" + user.getEmail() + ")"
     );

     return updatedUser;
 }


    // Safely delete a customer account - SUPER_ADMIN only
    public void deleteCustomer(Long userId, String currentAdminEmail) {

        Users user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("User account not found!"));

        // Prevent deleting the currently logged-in administrator
        if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new RuntimeException(
                "You cannot delete your own account!");
        }

        // Only CUSTOMER accounts can be deleted
        if (user.getRole() == null ||
            !user.getRole().equalsIgnoreCase("CUSTOMER")) {

            throw new RuntimeException(
                "Only CUSTOMER accounts can be deleted!");
        }

        // Protect customers who have existing orders
        if (!orderRepository.findByUser_Id(userId).isEmpty()) {
            throw new RuntimeException(
                "This customer has existing orders and cannot be deleted!");
        }

        // Protect customers who have cart items
        if (!cartItemRepository.findByUser_Id(userId).isEmpty()) {
            throw new RuntimeException(
                "This customer has items in their cart. Remove them before deletion!");
        }

        // Protect customers who have written reviews
        if (reviewRepository.countByUser_Id(userId) > 0) {
            throw new RuntimeException(
                "This customer has written reviews and cannot be deleted!");
        }

        // Save customer details before deletion
        String deletedCustomerEmail = user.getEmail();
        String deletedCustomerName = user.getName();

        // Delete customer
        userRepository.delete(user);

        // Record deletion in audit logs
        auditLogService.logAction(
            "USER_DELETED",
            currentAdminEmail,
            "Deleted customer account: "
                + deletedCustomerName + " (" + deletedCustomerEmail + ")"
        );
    }
}
