
package com.bookhaven.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bookhaven.model.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);

    boolean existsByName(String name);

    List<Category> findByNameContainingIgnoreCase(String name);

    List<Category> findAllByOrderByNameAsc();

    List<Category> findAllByOrderByNameDesc();

    // Soft delete methods

    List<Category> findByActiveTrue();

    List<Category> findByActiveFalse();

    Optional<Category> findByIdAndActiveTrue(Long id);

    List<Category> findByActiveTrueAndNameContainingIgnoreCase(String name);

    List<Category> findByActiveTrueOrderByNameAsc();

    List<Category> findByActiveTrueOrderByNameDesc();
}
