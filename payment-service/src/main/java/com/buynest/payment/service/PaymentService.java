package com.buynest.payment.service;

import com.buynest.payment.entity.Payment;
import com.buynest.payment.repository.PaymentRepository;
import com.buynest.dto.payment.PaymentRequest;
import com.buynest.dto.payment.PaymentResponse;
import com.buynest.exception.BadRequestException;
import com.buynest.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    /**
     * Generate unique payment number
     */
    private String generatePaymentNumber() {
        return "PAY-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Create a new payment
     */
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        // Check if payment already exists for order
        if (paymentRepository.findByOrderId(UUID.fromString(request.getOrderId())).isPresent()) {
            throw new BadRequestException("Payment already exists for order: " + request.getOrderId());
        }

        Payment.PaymentMethod paymentMethod = Payment.PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase());
        
        Payment payment = Payment.builder()
                .orderId(UUID.fromString(request.getOrderId()))
                .userId(UUID.fromString(request.getUserId()))
                .paymentNumber(generatePaymentNumber())
                .status(Payment.PaymentStatus.PENDING)
                .paymentMethod(paymentMethod)
                .amount(request.getAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .expiresAt(LocalDateTime.now().plusMinutes(30))
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        return mapToPaymentResponse(savedPayment);
    }

    /**
     * Get payment by ID
     */
    public PaymentResponse getPaymentById(String paymentId) {
        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));
        return mapToPaymentResponse(payment);
    }

    /**
     * Get payment by order ID
     */
    public PaymentResponse getPaymentByOrderId(String orderId) {
        Payment payment = paymentRepository.findByOrderId(UUID.fromString(orderId))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order: " + orderId));
        return mapToPaymentResponse(payment);
    }

    /**
     * Get payment by payment number
     */
    public PaymentResponse getPaymentByNumber(String paymentNumber) {
        Payment payment = paymentRepository.findByPaymentNumber(paymentNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentNumber));
        return mapToPaymentResponse(payment);
    }

    /**
     * Get payments by user ID
     */
    public List<PaymentResponse> getPaymentsByUserId(String userId) {
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(UUID.fromString(userId)).stream()
                .map(this::mapToPaymentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get payments by status
     */
    public List<PaymentResponse> getPaymentsByStatus(Payment.PaymentStatus status) {
        return paymentRepository.findByStatus(status).stream()
                .map(this::mapToPaymentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Process payment (simulate payment gateway processing)
     */
    @Transactional
    public PaymentResponse processPayment(String paymentId) {
        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        // Check if payment is in valid state
        if (payment.getStatus() != Payment.PaymentStatus.PENDING) {
            throw new BadRequestException("Payment is not in pending state");
        }

        // Check if payment has expired
        if (payment.getExpiresAt() != null && payment.getExpiresAt().isBefore(LocalDateTime.now())) {
            payment.setStatus(Payment.PaymentStatus.EXPIRED);
            payment.setFailureReason("Payment expired");
            paymentRepository.save(payment);
            throw new BadRequestException("Payment has expired");
        }

        // Simulate payment processing (in real implementation, this would call payment gateway)
        payment.setStatus(Payment.PaymentStatus.PROCESSING);
        payment.setProcessedAt(LocalDateTime.now());
        
        // Simulate successful payment (in real implementation, check gateway response)
        String transactionId = "TXN-" + System.currentTimeMillis();
        payment.setTransactionId(transactionId);
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setGatewayResponse("Payment processed successfully");

        Payment updatedPayment = paymentRepository.save(payment);
        return mapToPaymentResponse(updatedPayment);
    }

    /**
     * Process payment failure
     */
    @Transactional
    public PaymentResponse processPaymentFailure(String paymentId, String reason) {
        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        payment.setStatus(Payment.PaymentStatus.FAILED);
        payment.setFailureReason(reason);
        payment.setProcessedAt(LocalDateTime.now());

        Payment updatedPayment = paymentRepository.save(payment);
        return mapToPaymentResponse(updatedPayment);
    }

    /**
     * Cancel payment
     */
    @Transactional
    public PaymentResponse cancelPayment(String paymentId) {
        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        // Can only cancel pending or processing payments
        if (payment.getStatus() == Payment.PaymentStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel completed payment");
        }

        payment.setStatus(Payment.PaymentStatus.CANCELLED);

        Payment updatedPayment = paymentRepository.save(payment);
        return mapToPaymentResponse(updatedPayment);
    }

    /**
     * Refund payment
     */
    @Transactional
    public PaymentResponse refundPayment(String paymentId, BigDecimal amount) {
        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        // Can only refund completed payments
        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new BadRequestException("Can only refund completed payments");
        }

        // Check refund amount
        if (amount.compareTo(payment.getAmount()) > 0) {
            throw new BadRequestException("Refund amount cannot exceed payment amount");
        }

        // Process refund
        String refundId = "REF-" + System.currentTimeMillis();
        payment.setRefundId(UUID.randomUUID());
        payment.setRefundAmount(amount);
        payment.setRefundedAt(LocalDateTime.now());

        if (amount.compareTo(payment.getAmount()) == 0) {
            payment.setStatus(Payment.PaymentStatus.REFUNDED);
        } else {
            payment.setStatus(Payment.PaymentStatus.PARTIALLY_REFUNDED);
        }

        Payment updatedPayment = paymentRepository.save(payment);
        return mapToPaymentResponse(updatedPayment);
    }

    /**
     * Validate payment
     */
    public boolean validatePayment(String paymentId) {
        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        return payment.getStatus() == Payment.PaymentStatus.COMPLETED;
    }

    /**
     * Get payment status
     */
    public Payment.PaymentStatus getPaymentStatus(String paymentId) {
        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));
        return payment.getStatus();
    }

    // Helper methods for mapping entities to DTOs
    private PaymentResponse mapToPaymentResponse(Payment payment) {
        return PaymentResponse.builder()
                .paymentId(payment.getPaymentId().toString())
                .orderId(payment.getOrderId().toString())
                .userId(payment.getUserId().toString())
                .paymentNumber(payment.getPaymentNumber())
                .status(payment.getStatus().name())
                .paymentMethod(payment.getPaymentMethod().name())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .transactionId(payment.getTransactionId())
                .gatewayResponse(payment.getGatewayResponse())
                .failureReason(payment.getFailureReason())
                .processedAt(payment.getProcessedAt())
                .expiresAt(payment.getExpiresAt())
                .refundId(payment.getRefundId() != null ? payment.getRefundId().toString() : null)
                .refundAmount(payment.getRefundAmount())
                .refundedAt(payment.getRefundedAt())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
