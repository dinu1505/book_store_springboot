
package com.bookhaven.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bookhaven.model.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Find active books
    List<Book> findByActiveTrue();

    // Find inactive books
    List<Book> findByActiveFalse();

    // Search active books by title
    List<Book> findByActiveTrueAndTitleContainingIgnoreCase(String title);

    // Search active books by author
    List<Book> findByActiveTrueAndAuthorContainingIgnoreCase(String author);

    // Find active books by category
    List<Book> findByActiveTrueAndCategory_Id(Long categoryId);

    // Search active books by title or author
    List<Book> findByActiveTrueAndTitleContainingIgnoreCaseOrActiveTrueAndAuthorContainingIgnoreCase(
            String title, String author);

    // Existing methods (preserved)
    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByCategory_Id(Long categoryId);

    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
            String title, String author);

    long countByCategory_Id(Long categoryId);
    
    Optional<Book> findByIdAndActiveTrue(Long id);
}
