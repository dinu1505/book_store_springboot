
package com.bookhaven.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookhaven.model.Payment;
import com.bookhaven.model.Users;
import com.bookhaven.service.CartService;
import com.bookhaven.service.PaymentService;
import com.bookhaven.service.UserService;

@Controller
public class PaymentController {

    private final PaymentService paymentService;
    private final CartService cartService;
    private final UserService userService;

    public PaymentController(
            PaymentService paymentService,
            CartService cartService,
            UserService userService) {

        this.paymentService = paymentService;
        this.cartService = cartService;
        this.userService = userService;
    }

    // Display payment page
    @GetMapping("/payment")
    public String showPaymentPage(
            Principal principal,
            Model model) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        model.addAttribute(
                "cartItems",
                cartService.getCartItems(user.getId()));

        model.addAttribute(
                "cartTotal",
                cartService.calculateCartTotal(user.getId()));

        // Automatically load customer information
        model.addAttribute("customerName", user.getName());
        model.addAttribute("customerEmail", user.getEmail());

        return "payment";
    }

    // Process payment
    @PostMapping("/payment/process")
    public String processPayment(
            @RequestParam String paymentMethod,
            @RequestParam String customerName,
            @RequestParam String customerEmail,
            @RequestParam String phoneNumber,
            @RequestParam String deliveryAddress,
            @RequestParam String city,
            @RequestParam String postalCode,

            @RequestParam(required = false) String cardholderName,
            @RequestParam(required = false) String cardNumber,
            @RequestParam(required = false) String expiryDate,
            @RequestParam(required = false) String cvv,

            @RequestParam(required = false) String accountHolderName,
            @RequestParam(required = false) String bankName,
            @RequestParam(required = false) String accountNumber,
            @RequestParam(required = false) String transferReference,

            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            Users user = userService.getUserByEmail(principal.getName())
                    .orElseThrow(() ->
                        new RuntimeException("Customer not found!"));

            Payment payment = paymentService.processCartPayment(
                    user.getId(),
                    paymentMethod,
                    customerName,
                    customerEmail,
                    phoneNumber,
                    deliveryAddress,
                    city,
                    postalCode,
                    cardholderName,
                    cardNumber,
                    expiryDate,
                    cvv,
                    accountHolderName,
                    bankName,
                    accountNumber,
                    transferReference
            );

            return "redirect:/payment/success?paymentId="
                    + payment.getId();

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());

            return "redirect:/payment";
        }
    }

    // Display payment success page
    @GetMapping("/payment/success")
    public String showPaymentSuccess(
            @RequestParam Long paymentId,
            Principal principal,
            Model model) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        Payment payment = paymentService.getPaymentById(paymentId);

        if (!payment.getOrder().getUser().getId().equals(user.getId())) {
            throw new RuntimeException(
                    "You cannot access this payment!");
        }

        model.addAttribute("payment", payment);
        model.addAttribute("order", payment.getOrder());

        return "payment-success";
    }
}
