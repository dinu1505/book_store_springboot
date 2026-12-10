
package com.bookhaven.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bookhaven.model.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrder_Id(Long orderId);

    boolean existsByOrder_Id(Long orderId);

    // Search payments by transaction ID
    List<Payment> findByTransactionIdContainingIgnoreCase(String transactionId);

    // Filter payments by payment method
    List<Payment> findByPaymentMethod(String paymentMethod);

    // Filter payments by payment status
    List<Payment> findByPaymentStatus(String paymentStatus);
    

    // Retrieve all refunded payments
    List<Payment> findByPaymentStatusOrderByRefundDateDesc(String paymentStatus);

}
