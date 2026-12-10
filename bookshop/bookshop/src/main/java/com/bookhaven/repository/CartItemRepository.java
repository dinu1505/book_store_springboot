
package com.bookhaven.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bookhaven.model.CartItem;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUser_Id(Long userId);

    Optional<CartItem> findByUser_IdAndBook_Id(Long userId, Long bookId);

    Optional<CartItem> findByIdAndUser_Id(Long id, Long userId);

    void deleteByUser_Id(Long userId);

    void deleteByIdAndUser_Id(Long id, Long userId);
}
