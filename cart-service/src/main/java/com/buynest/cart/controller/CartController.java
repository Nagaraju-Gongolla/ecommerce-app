package com.buynest.cart.controller;

import com.buynest.dto.ApiResponse;
import com.buynest.dto.cart.AddToCartRequest;
import com.buynest.dto.cart.CartResponse;
import com.buynest.dto.cart.CartItemResponse;
import com.buynest.cart.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<CartResponse>> getCart(@PathVariable String userId) {
        UUID userUuid = UUID.fromString(userId);
        CartResponse response = cartService.getCartResponseByUserId(userUuid);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{userId}/items")
    public ResponseEntity<ApiResponse<CartItemResponse>> addItem(
            @PathVariable String userId,
            @Valid @RequestBody AddToCartRequest request) {
        UUID userUuid = UUID.fromString(userId);
        CartItemResponse response = cartService.addItemToCart(userUuid, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Item added to cart", response));
    }

    @PutMapping("/{userId}/items/{productId}")
    public ResponseEntity<ApiResponse<CartItemResponse>> updateItemQuantity(
            @PathVariable String userId,
            @PathVariable String productId,
            @RequestParam int quantity) {
        UUID userUuid = UUID.fromString(userId);
        UUID productUuid = UUID.fromString(productId);
        CartItemResponse response = cartService.updateItemQuantity(userUuid, productUuid, quantity);
        
        if (response == null) {
            return ResponseEntity.ok(ApiResponse.success("Item removed from cart", null));
        }
        return ResponseEntity.ok(ApiResponse.success("Item quantity updated", response));
    }

    @DeleteMapping("/{userId}/items/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeItem(
            @PathVariable String userId,
            @PathVariable String productId) {
        UUID userUuid = UUID.fromString(userId);
        UUID productUuid = UUID.fromString(productId);
        cartService.removeItemFromCart(userUuid, productUuid);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", null));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> clearCart(@PathVariable String userId) {
        UUID userUuid = UUID.fromString(userId);
        cartService.clearCart(userUuid);
        return ResponseEntity.ok(ApiResponse.success("Cart cleared", null));
    }

    @GetMapping("/{userId}/total")
    public ResponseEntity<ApiResponse<BigDecimal>> getCartTotal(@PathVariable String userId) {
        UUID userUuid = UUID.fromString(userId);
        BigDecimal total = cartService.calculateCartTotal(userUuid);
        return ResponseEntity.ok(ApiResponse.success(total));
    }

    @GetMapping("/{userId}/count")
    public ResponseEntity<ApiResponse<Integer>> getCartItemCount(@PathVariable String userId) {
        UUID userUuid = UUID.fromString(userId);
        int count = cartService.getTotalItems(userUuid);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @PostMapping("/{userId}/validate")
    public ResponseEntity<ApiResponse<Void>> validateCart(@PathVariable String userId) {
        UUID userUuid = UUID.fromString(userId);
        cartService.validateCart(userUuid);
        return ResponseEntity.ok(ApiResponse.success("Cart is valid", null));
    }
}