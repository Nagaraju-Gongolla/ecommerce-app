package com.buynest.cart.service;

import com.buynest.cart.entity.Cart;
import com.buynest.cart.entity.CartItem;
import com.buynest.cart.repository.CartRepository;
import com.buynest.dto.cart.AddToCartRequest;
import com.buynest.dto.cart.CartResponse;
import com.buynest.dto.cart.CartItemResponse;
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
public class CartService {

    private final CartRepository cartRepository;

    /**
     * Get cart by user ID, create if not exists
     */
    public Cart getCartByUserId(UUID userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> createCart(userId));
    }

    /**
     * Create a new cart for user
     */
    @Transactional
    public Cart createCart(UUID userId) {
        // Check if cart already exists
        if (cartRepository.findByUserId(userId).isPresent()) {
            throw new BadRequestException("Cart already exists for user: " + userId);
        }

        Cart cart = Cart.builder()
                .userId(userId)
                .items(new java.util.ArrayList<>())
                .totalItems(0)
                .build();

        return cartRepository.save(cart);
    }

    /**
     * Get cart response by user ID
     */
    public CartResponse getCartResponseByUserId(UUID userId) {
        Cart cart = getCartByUserId(userId);
        return mapToCartResponse(cart);
    }

    /**
     * Add item to cart
     */
    @Transactional
    public CartItemResponse addItemToCart(UUID userId, AddToCartRequest request) {
        Cart cart = getCartByUserId(userId);

        // Check if item already exists in cart
        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.getProductId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            // Update quantity
            existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
            existingItem.calculateSubtotal();
        } else {
            // Add new item
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .productId(UUID.fromString(request.getProductId()))
                    .productName(request.getProductName())
                    .productImageUrl(request.getProductImageUrl())
                    .price(request.getPrice())
                    .quantity(request.getQuantity())
                    .build();
            newItem.calculateSubtotal();
            cart.addItem(newItem);
        }

        cartRepository.save(cart);
        
        CartItem itemToReturn = existingItem != null ? existingItem : 
                cart.getItems().stream()
                    .filter(item -> item.getProductId().equals(request.getProductId()))
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException("Failed to add item to cart"));

        return mapToCartItemResponse(itemToReturn);
    }

    /**
     * Update item quantity in cart
     */
    @Transactional
    public CartItemResponse updateItemQuantity(UUID userId, UUID productId, int quantity) {
        Cart cart = getCartByUserId(userId);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item not found in cart"));

        if (quantity <= 0) {
            // Remove item if quantity is 0 or less
            cart.removeItem(item);
            cartRepository.save(cart);
            return null;
        }

        item.setQuantity(quantity);
        item.calculateSubtotal();
        cartRepository.save(cart);

        return mapToCartItemResponse(item);
    }

    /**
     * Remove item from cart
     */
    @Transactional
    public void removeItemFromCart(UUID userId, UUID productId) {
        Cart cart = getCartByUserId(userId);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item not found in cart"));

        cart.removeItem(item);
        cartRepository.save(cart);
    }

    /**
     * Clear all items from cart
     */
    @Transactional
    public void clearCart(UUID userId) {
        Cart cart = getCartByUserId(userId);
        cart.getItems().clear();
        cart.setTotalItems(0);
        cartRepository.save(cart);
    }

    /**
     * Calculate cart total
     */
    public BigDecimal calculateCartTotal(UUID userId) {
        Cart cart = getCartByUserId(userId);
        return cart.getItems().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Get total items in cart
     */
    public int getTotalItems(UUID userId) {
        Cart cart = getCartByUserId(userId);
        return cart.getTotalItems();
    }

    /**
     * Validate cart items (check stock, prices, etc.)
     */
    public void validateCart(UUID userId) {
        Cart cart = getCartByUserId(userId);
        
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        for (CartItem item : cart.getItems()) {
            if (item.getQuantity() <= 0) {
                throw new BadRequestException("Invalid quantity for product: " + item.getProductName());
            }
            if (item.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BadRequestException("Invalid price for product: " + item.getProductName());
            }
        }
    }

    // Helper methods for mapping entities to DTOs
    private CartResponse mapToCartResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(this::mapToCartItemResponse)
                .collect(Collectors.toList());

        BigDecimal totalPrice = cart.getItems().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .cartId(cart.getCartId().toString())
                .userId(cart.getUserId().toString())
                .items(itemResponses)
                .totalItems(cart.getTotalItems())
                .totalPrice(totalPrice)
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }

    private CartItemResponse mapToCartItemResponse(CartItem item) {
        return CartItemResponse.builder()
                .cartItemId(item.getCartItemId().toString())
                .productId(item.getProductId().toString())
                .productName(item.getProductName())
                .productImageUrl(item.getProductImageUrl())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }
}
