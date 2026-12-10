
package com.bookhaven.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.bookhaven.model.Users;
import com.bookhaven.service.CartService;
import com.bookhaven.service.UserService;

@Controller
public class CheckoutController {

    private final CartService cartService;
    private final UserService userService;

    public CheckoutController(
            CartService cartService,
            UserService userService) {

        this.cartService = cartService;
        this.userService = userService;
    }

    // Display checkout page
    @GetMapping("/checkout")
    public String showCheckout(
            Principal principal,
            Model model) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        model.addAttribute(
                "cartItems",
                cartService.getCartItems(user.getId())
        );

        model.addAttribute(
                "cartTotal",
                cartService.calculateCartTotal(user.getId())
        );

        return "checkout";
    }

    // Continue to payment without creating an order
    @PostMapping("/checkout/place-order")
    public String proceedToPayment() {

        return "redirect:/payment";
    }
}
