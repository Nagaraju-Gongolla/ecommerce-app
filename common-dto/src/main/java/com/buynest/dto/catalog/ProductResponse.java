package com.buynest.dto.catalog;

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
public class ProductResponse {
    private String productId;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer discountPercentage;
    private BigDecimal finalPrice;
    private String categoryId;
    private String categoryName;
    private CategoryResponse category;
    private CategoryResponse subCategory;
    private String brand;
    private String model;
    private String color;
    private String size;
    private Integer stockQuantity;
    private List<String> images;
    private String imageUrl;
    private String sku;
    private boolean isActive;
    private boolean isFeatured;
    private Double averageRating;
    private Integer totalReviews;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
