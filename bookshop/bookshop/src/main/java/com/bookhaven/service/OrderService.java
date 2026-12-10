
package com.bookhaven.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookhaven.model.Order;
import com.bookhaven.model.Users;
import com.bookhaven.repository.OrderRepository;
import com.bookhaven.repository.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    // Constructor injection
    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // Get all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Find an order by ID
    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Order not found!"));
    }

    // Get all orders belonging to a customer
    public List<Order> getCustomerOrders(Long userId) {

        return orderRepository
                .findByUser_IdOrderByOrderDateDesc(userId);
    }

    // Create a new order
    @Transactional
    public Order createOrder(
            Long userId,
            BigDecimal totalAmount) {

        if (totalAmount == null ||
                totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid order amount!");
        }

        Users user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("User not found!"));

        Order order = new Order();

        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");

        return orderRepository.save(order);
    }

    // Update order status
    @Transactional
    public Order updateOrderStatus(Long id, String status) {

        Order order = getOrderById(id);

        order.setStatus(status);

        return orderRepository.save(order);
    }

    // Cancel an order
    @Transactional
    public Order cancelOrder(Long id) {

        Order order = getOrderById(id);

        if ("DELIVERED".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException(
                    "Delivered orders cannot be cancelled!");
        }

        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException(
                    "This order is already cancelled!");
        }

        order.setStatus("CANCELLED");

        return orderRepository.save(order);
    }

    // Delete an order
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}
