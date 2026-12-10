
package com.bookhaven.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bookhaven.model.Users;
import com.bookhaven.service.CartService;
import com.bookhaven.service.UserService;

@Controller
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService,
                          UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    // Add a book to the customer's cart
    @PostMapping("/cart/add")
    public String addToCart(
            @RequestParam Long bookId,
            @RequestParam(defaultValue = "1") int quantity,
            Principal principal) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        cartService.addToCart(user.getId(), bookId, quantity);

        return "redirect:/cart";
    }

    // Display the customer's shopping cart
    @GetMapping("/cart")
    public String viewCart(Principal principal, Model model) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        model.addAttribute("cartItems",
                cartService.getCartItems(user.getId()));

        model.addAttribute("cartTotal",
                cartService.calculateCartTotal(user.getId()));

        return "cart";
    }
    

    // Update cart item quantity
    @PostMapping("/cart/update")
    public String updateCart(
            @RequestParam Long cartItemId,
            @RequestParam int quantity,
            Principal principal) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        cartService.updateQuantity(
                cartItemId,
                user.getId(),
                quantity
        );

        return "redirect:/cart";
    }

    // Remove a book from the cart
    @PostMapping("/cart/remove")
    public String removeFromCart(
            @RequestParam Long cartItemId,
            Principal principal) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        cartService.removeFromCart(cartItemId, user.getId());

        return "redirect:/cart";
    }

}
