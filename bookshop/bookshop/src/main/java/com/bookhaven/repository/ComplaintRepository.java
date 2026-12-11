
package com.bookhaven.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bookhaven.model.Complaint;

@Repository
public interface ComplaintRepository
        extends JpaRepository<Complaint, Long> {

    // Find complaints submitted by a specific customer
    List<Complaint> findByUser_IdOrderByCreatedAtDesc(Long userId);

    // Find all complaints, newest first
    List<Complaint> findAllByOrderByCreatedAtDesc();

    // Find complaints by status
    List<Complaint> findByStatusIgnoreCaseOrderByCreatedAtDesc(
            String status
    );
    
    long countByStatus(String status);

}
