
package com.bookhaven.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.bookhaven.model.Book;
import com.bookhaven.repository.BookRepository;

@Service
public class BookService {

    private final BookRepository bookRepository;

    // Constructor injection
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Get all books
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // Get a book by ID
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    // Add a new book
    public Book addBook(Book book) {
        return bookRepository.save(book);
    }

    // Update an existing book
    public Book updateBook(Long id, Book updatedBook) {

        Optional<Book> existingBook = bookRepository.findById(id);

        if (existingBook.isPresent()) {

            Book book = existingBook.get();

            book.setTitle(updatedBook.getTitle());
            book.setAuthor(updatedBook.getAuthor());
            book.setDescription(updatedBook.getDescription());
            book.setPrice(updatedBook.getPrice());
            book.setStock(updatedBook.getStock());
            book.setImage(updatedBook.getImage());
            book.setCategory(updatedBook.getCategory());

            return bookRepository.save(book);
        }

        throw new RuntimeException("Book not found with ID: " + id);
    }

 // Soft delete a book
    public void deleteBook(Long id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Book not found with ID: " + id));

        book.setActive(false);

        bookRepository.save(book);
    }
    
    // Search books by title
    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    // Search books by author
    public List<Book> searchByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    // Search books by title or author
    public List<Book> searchBooks(String keyword) {
        return bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                        keyword, keyword);
    }

    // Find books by category
    public List<Book> getBooksByCategory(Long categoryId) {
        return bookRepository.findByCategory_Id(categoryId);
    }
    
 // Get only active books for customers
    public List<Book> getActiveBooks() {
        return bookRepository.findByActiveTrue();
    }

    // Get an active book by ID
    public Optional<Book> getActiveBookById(Long id) {
        return bookRepository.findByIdAndActiveTrue(id);
    }

    // Search only active books
    public List<Book> searchActiveBooks(String keyword) {
        return bookRepository
                .findByActiveTrueAndTitleContainingIgnoreCaseOrActiveTrueAndAuthorContainingIgnoreCase(
                        keyword, keyword);
    }

    // Get active books by category
    public List<Book> getActiveBooksByCategory(Long categoryId) {
        return bookRepository.findByActiveTrueAndCategory_Id(categoryId);
    }
    
    public void restoreBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Book not found with ID: " + id));

        book.setActive(true);
        bookRepository.save(book);
    }
}
