package com.buynest.dto.order;

import com.buynest.dto.user.AddressResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private String orderId;
    private String orderNumber;
    private String userId;
    private List<OrderItemResponse> items;
    private AddressResponse shippingAddress;
    private String shippingAddressId;
    private String billingAddressId;
    private String paymentId;
    private String paymentMethod;
    private String paymentStatus;
    private String status;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal shippingCharges;
    private BigDecimal tax;
    private BigDecimal total;
    private BigDecimal totalAmount;
    private String trackingNumber;
    private String notes;
    private LocalDateTime orderedAt;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime orderDate;
    private LocalDateTime shippingDate;
    private LocalDateTime deliveryDate;
    private String shippingMethod;
    private BigDecimal shippingCost;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
