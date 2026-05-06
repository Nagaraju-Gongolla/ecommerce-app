package com.buynest.catalog.service;

import com.buynest.catalog.entity.Product;
import com.buynest.catalog.entity.Category;
import com.buynest.catalog.repository.ProductRepository;
import com.buynest.catalog.repository.CategoryRepository;
import com.buynest.dto.catalog.ProductRequest;
import com.buynest.dto.catalog.ProductResponse;
import com.buynest.dto.catalog.CategoryRequest;
import com.buynest.dto.catalog.CategoryResponse;
import com.buynest.exception.BadRequestException;
import com.buynest.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Create a new product
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(UUID.fromString(request.getCategoryId()))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.getCategoryId()));

        // Check if SKU already exists
        if (request.getSku() != null && productRepository.findBySku(request.getSku()).isPresent()) {
            throw new BadRequestException("Product with SKU already exists: " + request.getSku());
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .category(category)
                .brand(request.getBrand())
                .sku(request.getSku())
                .imageUrl(request.getImageUrl())
                .isActive(true)
                .build();

        Product savedProduct = productRepository.save(product);
        return mapToProductResponse(savedProduct);
    }

    /**
     * Get product by ID
     */
    public ProductResponse getProductById(String productId) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        return mapToProductResponse(product);
    }

    /**
     * Get product by SKU
     */
    public ProductResponse getProductBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));
        return mapToProductResponse(product);
    }

    /**
     * Get all active products
     */
    public List<ProductResponse> getAllActiveProducts() {
        return productRepository.findByIsActiveTrue().stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get products by category
     */
    public List<ProductResponse> getProductsByCategory(String categoryId) {
        return productRepository.findByCategoryCategoryIdAndIsActiveTrue(UUID.fromString(categoryId)).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Search products by name
     */
    public List<ProductResponse> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(name).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get products by brand
     */
    public List<ProductResponse> getProductsByBrand(String brand) {
        return productRepository.findByBrandAndIsActiveTrue(brand).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get products within price range
     */
    public List<ProductResponse> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetweenAndIsActiveTrue(minPrice, maxPrice).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get out of stock products
     */
    public List<ProductResponse> getOutOfStockProducts() {
        return productRepository.findByStockQuantityEqualsAndIsActiveTrue(0).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get low stock products
     */
    public List<ProductResponse> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update product
     */
    @Transactional
    public ProductResponse updateProduct(String productId, ProductRequest request) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        // Check if SKU is being changed and if it's already taken
        if (request.getSku() != null && !request.getSku().equals(product.getSku())) {
            if (productRepository.findBySku(request.getSku()).isPresent()) {
                throw new BadRequestException("Product with SKU already exists: " + request.getSku());
            }
            product.setSku(request.getSku());
        }

        // Update category if provided
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(UUID.fromString(request.getCategoryId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.getCategoryId()));
            product.setCategory(category);
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setBrand(request.getBrand());
        product.setImageUrl(request.getImageUrl());

        Product updatedProduct = productRepository.save(product);
        return mapToProductResponse(updatedProduct);
    }

    /**
     * Update stock quantity
     */
    @Transactional
    public ProductResponse updateStockQuantity(String productId, int quantity) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        product.setStockQuantity(quantity);
        Product updatedProduct = productRepository.save(product);
        return mapToProductResponse(updatedProduct);
    }

    /**
     * Reduce stock quantity (for order placement)
     */
    @Transactional
    public boolean reduceStock(String productId, int quantity) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        if (product.getStockQuantity() < quantity) {
            throw new BadRequestException("Insufficient stock for product: " + product.getName());
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);
        return true;
    }

    /**
     * Increase stock quantity
     */
    @Transactional
    public ProductResponse increaseStock(String productId, int quantity) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        product.setStockQuantity(product.getStockQuantity() + quantity);
        Product updatedProduct = productRepository.save(product);
        return mapToProductResponse(updatedProduct);
    }

    /**
     * Deactivate product
     */
    @Transactional
    public void deactivateProduct(String productId) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        product.setActive(false);
        productRepository.save(product);
    }

    /**
     * Activate product
     */
    @Transactional
    public void activateProduct(String productId) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        product.setActive(true);
        productRepository.save(product);
    }

    /**
     * Delete product
     */
    @Transactional
    public void deleteProduct(String productId) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        productRepository.delete(product);
    }

    /**
     * Check if product exists
     */
    public boolean productExists(String productId) {
        return productRepository.existsById(UUID.fromString(productId));
    }

    /**
     * Check if product is in stock
     */
    public boolean isInStock(String productId) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        return product.getStockQuantity() > 0 && product.isActive();
    }

    // Helper methods for mapping entities to DTOs
    private ProductResponse mapToProductResponse(Product product) {
        return ProductResponse.builder()
                .productId(product.getProductId().toString())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .categoryId(product.getCategory().getCategoryId().toString())
                .categoryName(product.getCategory().getName())
                .brand(product.getBrand())
                .sku(product.getSku())
                .imageUrl(product.getImageUrl())
                .isActive(product.isActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
