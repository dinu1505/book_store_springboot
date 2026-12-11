
package com.bookhaven.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.bookhaven.model.Book;
import com.bookhaven.service.BookService;
import com.bookhaven.service.CategoryService;
import com.bookhaven.service.ReviewService;

@Controller
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;

    public BookController(
            BookService bookService,
            CategoryService categoryService,
            ReviewService reviewService) {

        this.bookService = bookService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
    }

    // Add average ratings and review counts for a list of books
    private void addBookRatings(Model model, List<Book> books) {

        Map<Long, Double> ratings = new HashMap<>();
        Map<Long, Long> reviewCounts = new HashMap<>();

        for (Book book : books) {

            Long bookId = book.getId();

            ratings.put(
                    bookId,
                    reviewService.getAverageRating(bookId));

            reviewCounts.put(
                    bookId,
                    reviewService.getReviewCount(bookId));
        }

        model.addAttribute("ratings", ratings);
        model.addAttribute("reviewCounts", reviewCounts);
    }
    
 // Sort books according to customer selection
    private void sortBooks(List<Book> books, String sort) {

        switch (sort) {

            case "rating":
                books.sort(Comparator.comparing(
                        (Book book) -> {
                            Double rating =
                                    reviewService.getAverageRating(book.getId());

                            return rating == null ? 0.0 : rating;
                        }).reversed());
                break;

            case "priceLow":
                books.sort(Comparator.comparing(Book::getPrice));
                break;

            case "priceHigh":
                books.sort(Comparator.comparing(Book::getPrice).reversed());
                break;

            case "title":
                books.sort(Comparator.comparing(
                        Book::getTitle,
                        String.CASE_INSENSITIVE_ORDER));
                break;

            default:
                break;
        }
    }

    // Display all books
    @GetMapping("/books")
    public String showAllBooks(
            @RequestParam(defaultValue = "default") String sort,
            Model model) {

    	List<Book> books = bookService.getActiveBooks();

        sortBooks(books, sort);

        model.addAttribute("books", books);
        model.addAttribute("categories", categoryService.getActiveCategories());
        model.addAttribute("sort", sort);

        addBookRatings(model, books);

        return "books/list";
    }

    // Display individual book details and reviews
    @GetMapping("/books/{id}")
    public String showBookDetails(
            @PathVariable Long id,
            Model model,
            Principal principal) {

        model.addAttribute("book",
        		bookService.getActiveBookById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Book not found!")));

        model.addAttribute("reviews",
                reviewService.getBookReviews(id));

        model.addAttribute("averageRating",
                reviewService.getAverageRating(id));

        model.addAttribute("reviewCount",
                reviewService.getReviewCount(id));

        if (principal != null) {
            model.addAttribute("currentUserEmail",
                    principal.getName());
        }

        return "books/details";
    }

    // Search books by title or author
    @GetMapping("/books/search")
    public String searchBooks(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "default") String sort,
            Model model) {

    	List<Book> books = bookService.searchActiveBooks(keyword);

        sortBooks(books, sort);

        model.addAttribute("books", books);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);

        addBookRatings(model, books);

        return "books/list";
    }

 // Display books belonging to an active category
    @GetMapping("/books/category/{categoryId}")
    public String showBooksByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "default") String sort,
            Model model) {

        // Check whether the category is active
        model.addAttribute("selectedCategory",
                categoryService.getActiveCategoryById(categoryId)
                        .orElseThrow(() ->
                                new RuntimeException("Category not found!")));

        // Get active books belonging to this category
        List<Book> books =
                bookService.getActiveBooksByCategory(categoryId);

        sortBooks(books, sort);

        model.addAttribute("books", books);
        model.addAttribute("categories",
                categoryService.getActiveCategories());
        model.addAttribute("sort", sort);

        addBookRatings(model, books);

        return "books/list";
    }
}
