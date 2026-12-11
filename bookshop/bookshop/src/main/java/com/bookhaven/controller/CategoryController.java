
package com.bookhaven.controller;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bookhaven.model.Category;
import com.bookhaven.service.CategoryService;

@Controller
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    public String listCategories(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "") String sort,
            Model model) {

        List<Category> categories;

        // Search categories
        if (keyword != null && !keyword.trim().isEmpty()) {

            categories = categoryService.searchCategories(keyword.trim());

        } else {

            categories = categoryService.getActiveCategories();

        }

        // Apply sorting
        if ("az".equals(sort)) {

            categories.sort(
                Comparator.comparing(
                    Category::getName,
                    String.CASE_INSENSITIVE_ORDER
                )
            );

        } else if ("za".equals(sort)) {

            categories.sort(
                Comparator.comparing(
                    Category::getName,
                    String.CASE_INSENSITIVE_ORDER
                ).reversed()
            );

        }

        // Calculate book counts
        Map<Long, Long> bookCounts = new HashMap<>();

        for (Category category : categories) {

            long count = categoryService
                    .getBookCountByCategoryId(category.getId());

            bookCounts.put(category.getId(), count);
        }

        model.addAttribute("categories", categories);
        model.addAttribute("bookCounts", bookCounts);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);

        return "categories/list";
    }
}
