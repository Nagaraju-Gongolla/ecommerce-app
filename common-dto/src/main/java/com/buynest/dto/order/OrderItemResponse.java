package com.buynest.dto.order;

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
public class OrderItemResponse {
    private String orderItemId;
    private String productId;
    private String productName;
    private String productImage;
    private String productImageUrl;
    private String sku;
    private BigDecimal price;
    private BigDecimal discountedPrice;
    private BigDecimal finalPrice;
    private Integer quantity;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private String itemStatus;
    private Boolean isReviewed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
