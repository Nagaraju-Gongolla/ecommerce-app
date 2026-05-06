package com.buynest.payment.controller;

import com.buynest.dto.ApiResponse;
import com.buynest.dto.payment.PaymentRequest;
import com.buynest.dto.payment.PaymentResponse;
import com.buynest.payment.service.PaymentService;
import com.buynest.payment.entity.Payment;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment created successfully", response));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable String paymentId) {
        PaymentResponse response = paymentService.getPaymentById(paymentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrderId(@PathVariable String orderId) {
        PaymentResponse response = paymentService.getPaymentByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/number/{paymentNumber}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByNumber(@PathVariable String paymentNumber) {
        PaymentResponse response = paymentService.getPaymentByNumber(paymentNumber);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByUserId(@PathVariable String userId) {
        List<PaymentResponse> response = paymentService.getPaymentsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByStatus(@PathVariable String status) {
        Payment.PaymentStatus paymentStatus = Payment.PaymentStatus.valueOf(status.toUpperCase());
        List<PaymentResponse> response = paymentService.getPaymentsByStatus(paymentStatus);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{paymentId}/process")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@PathVariable String paymentId) {
        PaymentResponse response = paymentService.processPayment(paymentId);
        return ResponseEntity.ok(ApiResponse.success("Payment processed successfully", response));
    }

    @PostMapping("/{paymentId}/fail")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPaymentFailure(
            @PathVariable String paymentId,
            @RequestParam String reason) {
        PaymentResponse response = paymentService.processPaymentFailure(paymentId, reason);
        return ResponseEntity.ok(ApiResponse.success("Payment marked as failed", response));
    }

    @PostMapping("/{paymentId}/cancel")
    public ResponseEntity<ApiResponse<PaymentResponse>> cancelPayment(@PathVariable String paymentId) {
        PaymentResponse response = paymentService.cancelPayment(paymentId);
        return ResponseEntity.ok(ApiResponse.success("Payment cancelled", response));
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
            @PathVariable String paymentId,
            @RequestParam BigDecimal amount) {
        PaymentResponse response = paymentService.refundPayment(paymentId, amount);
        return ResponseEntity.ok(ApiResponse.success("Payment refunded", response));
    }

    @GetMapping("/{paymentId}/validate")
    public ResponseEntity<ApiResponse<Boolean>> validatePayment(@PathVariable String paymentId) {
        boolean isValid = paymentService.validatePayment(paymentId);
        return ResponseEntity.ok(ApiResponse.success(isValid));
    }

    @GetMapping("/{paymentId}/status")
    public ResponseEntity<ApiResponse<String>> getPaymentStatus(@PathVariable String paymentId) {
        Payment.PaymentStatus status = paymentService.getPaymentStatus(paymentId);
        return ResponseEntity.ok(ApiResponse.success(status.name()));
    }
}