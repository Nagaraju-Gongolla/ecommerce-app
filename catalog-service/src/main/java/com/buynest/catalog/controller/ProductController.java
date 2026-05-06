package com.buynest.catalog.controller;

import com.buynest.dto.ApiResponse;
import com.buynest.dto.catalog.ProductRequest;
import com.buynest.dto.catalog.ProductResponse;
import com.buynest.catalog.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", response));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable String productId) {
        ProductResponse response = productService.getProductById(productId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductBySku(@PathVariable String sku) {
        ProductResponse response = productService.getProductBySku(sku);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllActiveProducts() {
        List<ProductResponse> response = productService.getAllActiveProducts();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByCategory(
            @PathVariable String categoryId) {
        List<ProductResponse> response = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> searchProductsByName(
            @RequestParam String name) {
        List<ProductResponse> response = productService.searchProductsByName(name);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/brand/{brand}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByBrand(
            @PathVariable String brand) {
        List<ProductResponse> response = productService.getProductsByBrand(brand);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/price-range")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        List<ProductResponse> response = productService.getProductsByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/out-of-stock")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getOutOfStockProducts() {
        List<ProductResponse> response = productService.getOutOfStockProducts();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getLowStockProducts(
            @RequestParam(defaultValue = "10") int threshold) {
        List<ProductResponse> response = productService.getLowStockProducts(threshold);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable String productId,
            @Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.updateProduct(productId, request);
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", response));
    }

    @PatchMapping("/{productId}/stock")
    public ResponseEntity<ApiResponse<ProductResponse>> updateStockQuantity(
            @PathVariable String productId,
            @RequestParam int quantity) {
        ProductResponse response = productService.updateStockQuantity(productId, quantity);
        return ResponseEntity.ok(ApiResponse.success("Stock quantity updated", response));
    }

    @PostMapping("/{productId}/stock/increase")
    public ResponseEntity<ApiResponse<ProductResponse>> increaseStock(
            @PathVariable String productId,
            @RequestParam int quantity) {
        ProductResponse response = productService.increaseStock(productId, quantity);
        return ResponseEntity.ok(ApiResponse.success("Stock increased", response));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable String productId) {
        productService.deleteProduct(productId);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
    }

    @PatchMapping("/{productId}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivateProduct(@PathVariable String productId) {
        productService.deactivateProduct(productId);
        return ResponseEntity.ok(ApiResponse.success("Product deactivated", null));
    }

    @PatchMapping("/{productId}/activate")
    public ResponseEntity<ApiResponse<Void>> activateProduct(@PathVariable String productId) {
        productService.activateProduct(productId);
        return ResponseEntity.ok(ApiResponse.success("Product activated", null));
    }
}
