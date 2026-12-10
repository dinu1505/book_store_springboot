
package com.bookhaven.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookhaven.model.Book;
import com.bookhaven.model.CartItem;
import com.bookhaven.model.Users;
import com.bookhaven.repository.BookRepository;
import com.bookhaven.repository.CartItemRepository;
import com.bookhaven.repository.UserRepository;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    // Constructor injection
    public CartService(
            CartItemRepository cartItemRepository,
            BookRepository bookRepository,
            UserRepository userRepository) {

        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    // Add a book to the cart
    @Transactional
    public CartItem addToCart(Long userId, Long bookId, int quantity) {

        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero!");
        }

        Users user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("User not found!"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                    new RuntimeException("Book not found!"));

        if (book.getStock() < quantity) {
            throw new RuntimeException("Not enough books in stock!");
        }

        // Check whether the book already exists in the cart
        CartItem cartItem = cartItemRepository
                .findByUser_IdAndBook_Id(userId, bookId)
                .orElse(null);

        if (cartItem != null) {

            int newQuantity = cartItem.getQuantity() + quantity;

            if (newQuantity > book.getStock()) {
                throw new RuntimeException("Not enough books in stock!");
            }

            cartItem.setQuantity(newQuantity);

        } else {

            cartItem = new CartItem();
            cartItem.setUser(user);
            cartItem.setBook(book);
            cartItem.setQuantity(quantity);
        }

        return cartItemRepository.save(cartItem);
    }

    // Display all cart items for a customer
    public List<CartItem> getCartItems(Long userId) {
        return cartItemRepository.findByUser_Id(userId);
    }

    // Update the quantity of a cart item

   @Transactional
   public CartItem updateQuantity(Long cartItemId, Long userId, int quantity) {

        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero!");
        }

        CartItem cartItem = cartItemRepository
              .findByIdAndUser_Id(cartItemId, userId)
              .orElseThrow(() ->
                    new RuntimeException("Cart item not found!"));

        if (quantity > cartItem.getBook().getStock()) {
            throw new RuntimeException("Not enough books in stock!");
        }

        cartItem.setQuantity(quantity);

        return cartItemRepository.save(cartItem);
    }

    @Transactional
    public void removeFromCart(Long cartItemId, Long userId) {

        CartItem cartItem = cartItemRepository
               .findByIdAndUser_Id(cartItemId, userId)
               .orElseThrow(() ->
                    new RuntimeException("Cart item not found!"));

        cartItemRepository.delete(cartItem);
    }


    // Calculate the total price of the cart
    public BigDecimal calculateCartTotal(Long userId) {

        List<CartItem> cartItems = getCartItems(userId);

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cartItems) {

            BigDecimal itemTotal = item.getBook().getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(itemTotal);
        }

        return total;
    }

    // Clear all cart items for a customer
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUser_Id(userId);
    }
}
