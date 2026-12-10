
package com.bookhaven.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.bookhaven.model.Category;
import com.bookhaven.repository.CategoryRepository;
import com.bookhaven.repository.BookRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    // Constructor injection
    public CategoryService(
            CategoryRepository categoryRepository,
            BookRepository bookRepository) {

        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
    }

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
    
 // Get the number of books in a category
    public long getBookCountByCategoryId(Long categoryId) {
        return bookRepository.countByCategory_Id(categoryId);
    }

    // Get category by ID
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    // Get category by name
    public Optional<Category> getCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }

    // Add a new category
    public Category addCategory(Category category) {

        if (categoryRepository.existsByName(category.getName())) {
            throw new RuntimeException("Category already exists!");
        }

        return categoryRepository.save(category);
    }

    // Update an existing category
    public Category updateCategory(Long id, Category updatedCategory) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found with ID: " + id));

        Optional<Category> existingCategory =
                categoryRepository.findByName(updatedCategory.getName());

        if (existingCategory.isPresent()
                && !existingCategory.get().getId().equals(id)) {

            throw new RuntimeException("Category name already exists!");
        }

        category.setName(updatedCategory.getName());
        category.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(category);
    }

    // Delete category only if no books belong to it
    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found with ID: " + id));

        long bookCount = bookRepository.countByCategory_Id(id);

        if (bookCount > 0) {
            throw new RuntimeException(
                "Cannot delete this category because it contains books!");
        }

        categoryRepository.delete(category);
    }
    
    public List<Category> searchCategories(String keyword) {

        return categoryRepository.findByNameContainingIgnoreCase(keyword);

    }
    
    public List<Category> getCategoriesSortedAZ() {

        return categoryRepository.findAllByOrderByNameAsc();

    }

    public List<Category> getCategoriesSortedZA() {

        return categoryRepository.findAllByOrderByNameDesc();

    }
}
