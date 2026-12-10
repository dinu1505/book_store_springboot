
package com.bookhaven.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookhaven.model.Book;
import com.bookhaven.model.CartItem;
import com.bookhaven.model.Order;
import com.bookhaven.model.OrderItem;
import com.bookhaven.repository.BookRepository;
import com.bookhaven.repository.CartItemRepository;
import com.bookhaven.repository.OrderItemRepository;
import com.bookhaven.repository.OrderRepository;

@Service
public class CheckoutService {

    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final BookRepository bookRepository;

    public CheckoutService(
            CartItemRepository cartItemRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            BookRepository bookRepository) {

        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.bookRepository = bookRepository;
    }

    // Create an order from the customer's shopping cart
 // Create an order without delivery information (backward compatibility)
    @Transactional
    public Order checkout(Long userId) {
        return checkout(userId, null, null, null, null, null, null);
    }
 // Create an order with customer delivery information
    @Transactional
    public Order checkout(
            Long userId,
            String customerName,
            String customerEmail,
            String phoneNumber,
            String deliveryAddress,
            String city,
            String postalCode) {
        // Get customer's cart items
        List<CartItem> cartItems =
                cartItemRepository.findByUser_Id(userId);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Your shopping cart is empty!");
        }

        // Calculate the order total
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cartItems) {

            Book book = item.getBook();

            if (book.getStock() < item.getQuantity()) {
                throw new RuntimeException(
                        "Not enough stock for: " + book.getTitle());
            }

            BigDecimal itemTotal = book.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(itemTotal);
        }

     // Create the order
        Order order = new Order();

        order.setUser(cartItems.get(0).getUser());
        order.setTotalAmount(total);
        order.setStatus("PENDING");

        // Save customer delivery information
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setPhoneNumber(phoneNumber);
        order.setDeliveryAddress(deliveryAddress);
        order.setCity(city);
        order.setPostalCode(postalCode);

        Order savedOrder = orderRepository.save(order);

        // Create order items and reduce book stock
        for (CartItem item : cartItems) {

            Book book = item.getBook();

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(savedOrder);
            orderItem.setBook(book);
            orderItem.setQuantity(item.getQuantity());

            // Save the purchase price
            orderItem.setPrice(book.getPrice());

            orderItemRepository.save(orderItem);

            // Reduce available stock
            book.setStock(book.getStock() - item.getQuantity());

            bookRepository.save(book);
        }

        // Clear customer's shopping cart
        cartItemRepository.deleteByUser_Id(userId);

        return savedOrder;
    }
}
