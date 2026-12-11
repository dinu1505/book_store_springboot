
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

    // Get active categories
    public List<Category> getActiveCategories() {
        return categoryRepository.findByActiveTrue();
    }

    // Get deleted categories
    public List<Category> getDeletedCategories() {
        return categoryRepository.findByActiveFalse();
    }

    // Get the number of books in a category
    public long getBookCountByCategoryId(Long categoryId) {
        return bookRepository.countByCategory_Id(categoryId);
    }

    // Get category by ID
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    // Get active category by ID
    public Optional<Category> getActiveCategoryById(Long id) {
        return categoryRepository.findByIdAndActiveTrue(id);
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

        category.setActive(true);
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

    // Soft delete category
    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found with ID: " + id));

        category.setActive(false);
        categoryRepository.save(category);
    }

    // Restore deleted category
    public void restoreCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found with ID: " + id));

        category.setActive(true);
        categoryRepository.save(category);
    }

    // Search active categories
    public List<Category> searchCategories(String keyword) {
        return categoryRepository
                .findByActiveTrueAndNameContainingIgnoreCase(keyword);
    }

    // Get active categories sorted A-Z
    public List<Category> getCategoriesSortedAZ() {
        return categoryRepository.findByActiveTrueOrderByNameAsc();
    }

    // Get active categories sorted Z-A
    public List<Category> getCategoriesSortedZA() {
        return categoryRepository.findByActiveTrueOrderByNameDesc();
    }
}
