
package com.bookhaven.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.bookhaven.model.Book;
import com.bookhaven.model.Order;
import com.bookhaven.model.OrderItem;
import com.bookhaven.repository.BookRepository;
import com.bookhaven.repository.OrderItemRepository;
import com.bookhaven.repository.OrderRepository;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;

    // Constructor injection
    public OrderItemService(
            OrderItemRepository orderItemRepository,
            OrderRepository orderRepository,
            BookRepository bookRepository) {

        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
    }

    // Get all items belonging to an order
    public List<OrderItem> getOrderItems(Long orderId) {

        return orderItemRepository.findByOrder_Id(orderId);
    }

    // Find an order item by ID
    public OrderItem getOrderItemById(Long id) {

        return orderItemRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Order item not found!"));
    }

    // Add a book to an order
    public OrderItem addOrderItem(
            Long orderId,
            Long bookId,
            int quantity) {

        if (quantity <= 0) {
            throw new RuntimeException(
                    "Quantity must be greater than zero!");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                    new RuntimeException("Order not found!"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                    new RuntimeException("Book not found!"));

        if (book.getStock() < quantity) {
            throw new RuntimeException(
                    "Not enough books available in stock!");
        }

        OrderItem orderItem = new OrderItem();

        orderItem.setOrder(order);
        orderItem.setBook(book);
        orderItem.setQuantity(quantity);

        // Save the current book price at purchase time
        orderItem.setPrice(book.getPrice());

        return orderItemRepository.save(orderItem);
    }

    // Calculate the total of an order's items
    public BigDecimal calculateOrderItemsTotal(Long orderId) {

        List<OrderItem> items = getOrderItems(orderId);

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {

            BigDecimal itemTotal = item.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(itemTotal);
        }

        return total;
    }

    // Delete an order item
    public void deleteOrderItem(Long id) {

        orderItemRepository.deleteById(id);
    }
}
