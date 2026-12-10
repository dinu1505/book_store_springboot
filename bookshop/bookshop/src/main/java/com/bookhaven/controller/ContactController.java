
package com.bookhaven.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookhaven.model.ContactMessage;
import com.bookhaven.service.ContactMessageService;

@Controller
public class ContactController {

    private final ContactMessageService contactMessageService;

    public ContactController(
            ContactMessageService contactMessageService) {

        this.contactMessageService = contactMessageService;
    }

    // Display Contact Us page
    @GetMapping("/contact")
    public String showContactPage() {

        return "contact";
    }

    // Submit customer contact message
    @PostMapping("/contact")
    public String submitContactMessage(

            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String message,

            RedirectAttributes redirectAttributes) {

        // Validate customer information
        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || message == null || message.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please complete all required fields!");

            return "redirect:/contact";
        }

        if (message.length() > 2000) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Your message cannot exceed 2000 characters!");

            return "redirect:/contact";
        }

        // Create contact message
        ContactMessage contactMessage = new ContactMessage();

        contactMessage.setName(name.trim());
        contactMessage.setEmail(email.trim());
        contactMessage.setPhoneNumber(
                phoneNumber == null ? null : phoneNumber.trim());
        contactMessage.setMessage(message.trim());

        // Save message
        contactMessageService.saveMessage(contactMessage);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your message has been submitted successfully!");

        return "redirect:/contact";
    }
}
