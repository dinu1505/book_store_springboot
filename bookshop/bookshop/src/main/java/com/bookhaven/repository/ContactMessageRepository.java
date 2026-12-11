
package com.bookhaven.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bookhaven.model.ContactMessage;

@Repository
public interface ContactMessageRepository
        extends JpaRepository<ContactMessage, Long> {

    List<ContactMessage> findByStatusOrderBySubmittedAtDesc(String status);

    List<ContactMessage> findAllByOrderBySubmittedAtDesc();

    List<ContactMessage> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String email);
    
    long countByStatus(String status);
}
