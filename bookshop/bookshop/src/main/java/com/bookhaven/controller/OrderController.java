
package com.bookhaven.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.bookhaven.model.Order;
import com.bookhaven.model.Users;
import com.bookhaven.repository.OrderItemRepository;
import com.bookhaven.repository.OrderRepository;
import com.bookhaven.service.UserService;

@Controller
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserService userService;

    public OrderController(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            UserService userService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userService = userService;
    }

    // Display customer order history
    @GetMapping("/my-orders")
    public String showMyOrders(Principal principal, Model model) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        model.addAttribute(
                "orders",
                orderRepository.findByUser_IdOrderByOrderDateDesc(user.getId())
        );

        return "orders/my-orders";
    }

    // Display individual order details
    @GetMapping("/my-orders/{orderId}")
    public String showOrderDetails(
            @PathVariable Long orderId,
            Principal principal,
            Model model) {

        Users user = userService.getUserByEmail(principal.getName())
                .orElseThrow(() ->
                    new RuntimeException("Customer not found!"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                    new RuntimeException("Order not found!"));

        // Check whether this order belongs to the logged-in customer
        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot access this order!");
        }


        model.addAttribute("order", order);

        model.addAttribute(
                "orderItems",
                orderItemRepository.findByOrder_Id(orderId)
        );
        
        return "orders/order-details";
    }
}
