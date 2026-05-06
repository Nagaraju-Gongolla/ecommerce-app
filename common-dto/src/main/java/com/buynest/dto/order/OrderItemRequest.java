package com.buynest.dto.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {
    private String productId;
    private String productName;
    private String productImageUrl;
    private String sku;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
}
