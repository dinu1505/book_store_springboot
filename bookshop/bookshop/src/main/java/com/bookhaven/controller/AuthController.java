
package com.bookhaven.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import com.bookhaven.model.Users;
import com.bookhaven.service.UserService;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.Duration;

@Controller
public class AuthController {

	private final UserService userService;
	private final UserDetailsService userDetailsService;

	public AuthController(
	        UserService userService,
	        UserDetailsService userDetailsService) {

	    this.userService = userService;
	    this.userDetailsService = userDetailsService;
	}

    // Display registration page
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("user", new Users());
        return "auth/register";
    }


 // Process customer registration
 @PostMapping("/register")
 public String registerUser(
	        @ModelAttribute("user") Users user,
	        @RequestParam("confirmPassword") String confirmPassword,
	        HttpServletRequest request,
	        RedirectAttributes redirectAttributes) {

     try {

         String password = user.getPassword();

         // Check minimum password length
         if (password == null || password.length() < 8) {
             throw new RuntimeException(
                 "Password must contain at least 8 characters."
             );
         }

         // Check for lowercase and uppercase letters
         if (!password.matches("^(?=.*[a-z])(?=.*[A-Z]).+$")) {
             throw new RuntimeException(
                 "Password must contain at least one lowercase and one uppercase letter."
             );
         }

         // Check password confirmation
         if (!password.equals(confirmPassword)) {
             throw new RuntimeException(
                 "Password and Confirm Password do not match."
             );
         }

         // Register user
         userService.registerUser(user);

      // Load the newly registered customer
         UserDetails userDetails =
                 userDetailsService.loadUserByUsername(user.getEmail());

         // Create authentication
         Authentication authentication =
                 new UsernamePasswordAuthenticationToken(
                         userDetails,
                         null,
                         userDetails.getAuthorities()
                 );

         // Create security context
         SecurityContext context =
                 SecurityContextHolder.createEmptyContext();

         context.setAuthentication(authentication);

         SecurityContextHolder.setContext(context);

         // Save authentication in the session
         HttpSessionSecurityContextRepository securityRepository =
                 new HttpSessionSecurityContextRepository();

         securityRepository.saveContext(
                 context,
                 request,
                 null
         );

         // Success message
         redirectAttributes.addFlashAttribute(
                 "success",
                 "Registration successful! Welcome to BookHaven."
         );

         return "redirect:/";

     } catch (RuntimeException e) {

         redirectAttributes.addFlashAttribute(
             "error",
             e.getMessage()
         );

         return "redirect:/register";
     }
 }

 // Display login page
 @GetMapping("/login")
 public String showLoginPage(
         @RequestParam(value = "error", required = false) String error,
         @RequestParam(value = "logout", required = false) String logout,
         @RequestParam(value = "locked", required = false) String locked,
         Model model) {

     if (locked != null) {
         model.addAttribute(
             "error",
             "Your account is suspended and your 2-day restricted access period has expired. Please contact the administrator."
         );

     } else if (error != null) {
         model.addAttribute(
             "error",
             "Invalid email or password!"
         );
     }

     if (logout != null) {
         model.addAttribute(
             "success",
             "You have logged out successfully."
         );
     }

     return "auth/login";
 }


 // Display account suspension information
 @GetMapping("/account-suspended")
 public String showSuspendedAccount(
         Principal principal,
         Model model) {

     // Customer is not logged in
     if (principal == null) {
         model.addAttribute(
             "message",
             "Your account may be suspended. Please log in to view your account information. If your 2-day restricted access period has expired, contact the administrator."
         );

         return "auth/account-suspended";
     }

     Users user = userService.getUserByEmail(principal.getName())
             .orElseThrow(() ->
                 new RuntimeException("Customer not found!"));

     model.addAttribute("user", user);
     model.addAttribute("suspensionReason", user.getSuspensionReason());

     if (user.getSuspendedAt() != null) {

         LocalDateTime expiryDate =
                 user.getSuspendedAt().plusDays(2);

         Duration remaining = Duration.between(
                 LocalDateTime.now(),
                 expiryDate
         );

         long remainingDays = Math.max(0, remaining.toDays());

         long remainingHours = Math.max(
                 0,
                 remaining.toHours() % 24
         );

         model.addAttribute("remainingDays", remainingDays);
         model.addAttribute("remainingHours", remainingHours);
         model.addAttribute("suspendedAt", user.getSuspendedAt());
     }

     return "auth/account-suspended";
 }


}
