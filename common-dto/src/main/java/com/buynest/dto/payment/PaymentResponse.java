package com.buynest.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private String paymentId;
    private String paymentNumber;
    private String orderId;
    private String userId;
    private String paymentMethod;
    private String status;
    private String paymentStatus;
    private BigDecimal amount;
    private String currency;
    private String transactionId;
    private String gatewayResponse;
    private String gatewayResponseCode;
    private String gatewayResponseMessage;
    private String cardLastFour;
    private String walletType;
    private String upiId;
    private String failureReason;
    private String refundId;
    private BigDecimal refundAmount;
    private LocalDateTime refundedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime processedAt;
    private LocalDateTime expiresAt;
}
