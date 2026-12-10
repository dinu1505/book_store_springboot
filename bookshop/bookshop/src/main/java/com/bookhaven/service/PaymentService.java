
package com.bookhaven.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookhaven.model.Order;
import com.bookhaven.model.Payment;
import com.bookhaven.repository.OrderRepository;
import com.bookhaven.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final CheckoutService checkoutService;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            CheckoutService checkoutService) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.checkoutService = checkoutService;
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Get payment by ID
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Payment not found!"));
    }

    // Get payment using order ID
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrder_Id(orderId)
                .orElseThrow(() ->
                    new RuntimeException(
                        "Payment not found for this order!"));
    }

    	// Process the complete customer purchase
    	@Transactional
    	public Payment processCartPayment(
    	        Long userId,
    	        String paymentMethod,
    	        String customerName,
    	        String customerEmail,
    	        String phoneNumber,
    	        String deliveryAddress,
    	        String city,
    	        String postalCode,
    	        String cardholderName,
    	        String cardNumber,
    	        String expiryDate,
    	        String cvv,
    	        String accountHolderName,
    	        String bankName,
    	        String accountNumber,
    	        String transferReference) {

    	    // Validate payment method
    	    if (!"CARD".equals(paymentMethod)
    	            && !"BANK_TRANSFER".equals(paymentMethod)
    	            && !"CASH_ON_DELIVERY".equals(paymentMethod)) {

    	        throw new RuntimeException("Invalid payment method!");
    	    }

    	    // Validate customer information
    	    if (customerName == null || customerName.isBlank()
    	            || customerEmail == null || customerEmail.isBlank()
    	            || phoneNumber == null || phoneNumber.isBlank()
    	            || deliveryAddress == null || deliveryAddress.isBlank()
    	            || city == null || city.isBlank()
    	            || postalCode == null || postalCode.isBlank()) {

    	        throw new RuntimeException(
    	                "Please complete all customer and delivery information!");
    	    }

    	    // Validate selected payment method information
    	    if ("CARD".equals(paymentMethod)) {

    	        if (cardholderName == null || cardholderName.isBlank()
    	                || cardNumber == null
    	                || !cardNumber.replaceAll("\\s", "").matches("\\d{13,19}")
    	                || expiryDate == null
    	                || !expiryDate.matches("(0[1-9]|1[0-2])/\\d{2}")
    	                || cvv == null
    	                || !cvv.matches("\\d{3,4}")) {

    	            throw new RuntimeException(
    	                    "Please enter valid card information!");
    	        }

    	    } else if ("BANK_TRANSFER".equals(paymentMethod)) {

    	        if (accountHolderName == null || accountHolderName.isBlank()
    	                || bankName == null || bankName.isBlank()
    	                || accountNumber == null
    	                || !accountNumber.matches("\\d{4}")
    	                || transferReference == null
    	                || transferReference.isBlank()) {

    	            throw new RuntimeException(
    	                    "Please enter valid bank transfer information. "
    	                    + "Use the last four digits of your account number.");
    	        }
    	    }

    	    // Create order with customer delivery information
    	    Order order = checkoutService.checkout(
    	            userId,
    	            customerName.trim(),
    	            customerEmail.trim(),
    	            phoneNumber.trim(),
    	            deliveryAddress.trim(),
    	            city.trim(),
    	            postalCode.trim()
    	    );

    	    // Create payment record
    	    Payment payment = createPendingPayment(
    	            order.getId(),
    	            paymentMethod
    	    );

    	    // Cash on Delivery: keep payment pending
    	    if ("CASH_ON_DELIVERY".equals(paymentMethod)) {
    	        return payment;
    	    }

    	    // Simulate successful card or bank payment
    	    return simulateSuccessfulPayment(
    	            payment.getId(),
    	            "BOOKHAVEN-" + payment.getId()
    	    );
    	}

    // Create a pending payment
    @Transactional
    public Payment createPendingPayment(
            Long orderId,
            String paymentMethod) {

        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new RuntimeException(
                    "Payment method is required!");
        }

        if (paymentRepository.existsByOrder_Id(orderId)) {
            throw new RuntimeException(
                    "Payment already exists for this order!");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                    new RuntimeException("Order not found!"));

        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus("PENDING");

        return paymentRepository.save(payment);
    }

    // Simulate a successful payment
    @Transactional
    public Payment simulateSuccessfulPayment(
            Long paymentId,
            String transactionId) {

        Payment payment = getPaymentById(paymentId);

        if (!"PENDING".equalsIgnoreCase(
                payment.getPaymentStatus())) {

            throw new RuntimeException(
                    "Only pending payments can be completed!");
        }

        if (transactionId == null || transactionId.isBlank()) {
            throw new RuntimeException(
                    "Transaction ID is required!");
        }

        payment.setTransactionId(transactionId);
        payment.setPaymentStatus("SUCCESS");

        Payment savedPayment = paymentRepository.save(payment);

     // Keep the order pending until admin reviews it
        Order order = payment.getOrder();
        order.setStatus("PENDING");

        orderRepository.save(order);

        return savedPayment;
    }

 // Confirm Cash on Delivery payment after receiving money
    @Transactional
    public Payment confirmCashOnDeliveryPayment(Long paymentId) {

        Payment payment = getPaymentById(paymentId);

        // Only allow Cash on Delivery payments
        if (!"CASH_ON_DELIVERY".equalsIgnoreCase(
                payment.getPaymentMethod())) {

            throw new RuntimeException(
                    "This is not a Cash on Delivery payment!");
        }

        // Only pending payments can be confirmed
        if (!"PENDING".equalsIgnoreCase(
                payment.getPaymentStatus())) {

            throw new RuntimeException(
                    "Only pending payments can be confirmed!");
        }

        // Mark payment as successful
        payment.setPaymentStatus("SUCCESS");

        // Generate a reference for the collected COD payment
        payment.setTransactionId("COD-" + payment.getId());

        return paymentRepository.save(payment);
    }
    
    // Simulate a failed payment
    @Transactional
    public Payment markPaymentFailed(Long paymentId) {

        Payment payment = getPaymentById(paymentId);

        if (!"PENDING".equalsIgnoreCase(
                payment.getPaymentStatus())) {

            throw new RuntimeException(
                    "Only pending payments can be marked failed!");
        }

        payment.setPaymentStatus("FAILED");

        return paymentRepository.save(payment);
    }
    

    // Process a payment refund
    @Transactional
    public Payment refundPayment(Long paymentId) {

        Payment payment = getPaymentById(paymentId);

        // Only successful payments can be refunded
        if (!"SUCCESS".equalsIgnoreCase(
                payment.getPaymentStatus())) {

            throw new RuntimeException(
                    "Only successful payments can be refunded!");
        }

        // Update payment status
        payment.setPaymentStatus("REFUNDED");

        // Record refund date
        payment.setRefundDate(java.time.LocalDateTime.now());

        return paymentRepository.save(payment);
    }

}
