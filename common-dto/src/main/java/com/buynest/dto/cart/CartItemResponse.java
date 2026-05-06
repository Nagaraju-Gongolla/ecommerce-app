package com.buynest.dto.cart;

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
public class CartItemResponse {
    private String cartItemId;
    private String productId;
    private String productName;
    private String productImage;
    private String productImageUrl;
    private BigDecimal price;
    private BigDecimal discountedPrice;
    private BigDecimal finalPrice;
    private Integer quantity;
    private BigDecimal subtotal;
    private Integer availableStock;
    private boolean isAvailable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
