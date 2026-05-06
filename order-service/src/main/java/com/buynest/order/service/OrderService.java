package com.buynest.order.service;

import com.buynest.order.entity.Order;
import com.buynest.order.entity.OrderItem;
import com.buynest.order.repository.OrderRepository;
import com.buynest.dto.order.OrderRequest;
import com.buynest.dto.order.OrderItemRequest;
import com.buynest.dto.order.OrderResponse;
import com.buynest.dto.order.OrderItemResponse;
import com.buynest.exception.BadRequestException;
import com.buynest.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    /**
     * Generate unique order number
     */
    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Create a new order
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        // Validate request
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("Order must have at least one item");
        }

        // Create order
        Order order = Order.builder()
                .userId(UUID.fromString(request.getUserId()))
                .orderNumber(generateOrderNumber())
                .status(Order.OrderStatus.PENDING)
                .shippingAddressId(request.getShippingAddressId() != null ? UUID.fromString(request.getShippingAddressId()) : null)
                .billingAddressId(request.getBillingAddressId() != null ? UUID.fromString(request.getBillingAddressId()) : null)
                .orderDate(LocalDateTime.now())
                .shippingMethod(request.getShippingMethod())
                .shippingCost(request.getShippingCost() != null ? request.getShippingCost() : BigDecimal.ZERO)
                .taxAmount(request.getTaxAmount() != null ? request.getTaxAmount() : BigDecimal.ZERO)
                .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO)
                .notes(request.getNotes())
                .build();

        // Add items
        for (OrderItemRequest itemRequest : request.getItems()) {
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .productId(UUID.fromString(itemRequest.getProductId()))
                    .productName(itemRequest.getProductName())
                    .productImageUrl(itemRequest.getProductImageUrl())
                    .sku(itemRequest.getSku())
                    .price(itemRequest.getPrice())
                    .quantity(itemRequest.getQuantity())
                    .discountAmount(itemRequest.getDiscountAmount() != null ? itemRequest.getDiscountAmount() : BigDecimal.ZERO)
                    .taxAmount(itemRequest.getTaxAmount() != null ? itemRequest.getTaxAmount() : BigDecimal.ZERO)
                    .reviewed(false)
                    .build();
            item.calculateSubtotal();
            order.addItem(item);
        }

        // Calculate total
        order.calculateTotal();

        Order savedOrder = orderRepository.save(order);
        return mapToOrderResponse(savedOrder);
    }

    /**
     * Get order by ID
     */
    public OrderResponse getOrderById(String orderId) {
        Order order = orderRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return mapToOrderResponse(order);
    }

    /**
     * Get order by order number
     */
    public OrderResponse getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
        return mapToOrderResponse(order);
    }

    /**
     * Get orders by user ID
     */
    public List<OrderResponse> getOrdersByUserId(String userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(UUID.fromString(userId)).stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get orders by status
     */
    public List<OrderResponse> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status).stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update order status
     */
    @Transactional
    public OrderResponse updateOrderStatus(String orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        order.setStatus(status);

        // Update timestamps based on status
        switch (status) {
            case CONFIRMED:
                // Order confirmed, no additional timestamp
                break;
            case PROCESSING:
                // Order being processed
                break;
            case SHIPPED:
                order.setShippingDate(LocalDateTime.now());
                break;
            case DELIVERED:
                order.setDeliveryDate(LocalDateTime.now());
                break;
            case CANCELLED:
                // Handle cancellation logic if needed
                break;
            default:
                break;
        }

        Order updatedOrder = orderRepository.save(order);
        return mapToOrderResponse(updatedOrder);
    }

    /**
     * Add tracking number to order
     */
    @Transactional
    public OrderResponse addTrackingNumber(String orderId, String trackingNumber) {
        Order order = orderRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        order.setTrackingNumber(trackingNumber);
        
        // If order is not shipped, update status to shipped
        if (order.getStatus() == Order.OrderStatus.CONFIRMED || order.getStatus() == Order.OrderStatus.PROCESSING) {
            order.setStatus(Order.OrderStatus.SHIPPED);
            order.setShippingDate(LocalDateTime.now());
        }

        Order updatedOrder = orderRepository.save(order);
        return mapToOrderResponse(updatedOrder);
    }

    /**
     * Cancel order
     */
    @Transactional
    public OrderResponse cancelOrder(String orderId) {
        Order order = orderRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        // Check if order can be cancelled
        if (order.getStatus() == Order.OrderStatus.SHIPPED || order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new BadRequestException("Cannot cancel order that has already been shipped or delivered");
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        Order updatedOrder = orderRepository.save(order);
        return mapToOrderResponse(updatedOrder);
    }

    /**
     * Update payment ID for order
     */
    @Transactional
    public OrderResponse updatePaymentId(String orderId, String paymentId) {
        Order order = orderRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        order.setPaymentId(UUID.fromString(paymentId));
        
        // Update status to confirmed if payment is successful
        if (order.getStatus() == Order.OrderStatus.PENDING) {
            order.setStatus(Order.OrderStatus.CONFIRMED);
        }

        Order updatedOrder = orderRepository.save(order);
        return mapToOrderResponse(updatedOrder);
    }

    /**
     * Get recent orders
     */
    public List<OrderResponse> getRecentOrders(int limit) {
        return orderRepository.findTopByOrderByOrderDateDesc(PageRequest.of(0, limit)).stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get orders by date range
     */
    public List<OrderResponse> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByOrderDateBetween(startDate, endDate).stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    /**
     * Calculate order total
     */
    public BigDecimal calculateOrderTotal(String orderId) {
        Order order = orderRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return order.getTotalAmount();
    }

    // Helper methods for mapping entities to DTOs
    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(this::mapToOrderItemResponse)
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .orderId(order.getOrderId().toString())
                .userId(order.getUserId().toString())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus().name())
                .items(itemResponses)
                .totalAmount(order.getTotalAmount())
                .shippingAddressId(order.getShippingAddressId() != null ? order.getShippingAddressId().toString() : null)
                .billingAddressId(order.getBillingAddressId() != null ? order.getBillingAddressId().toString() : null)
                .paymentId(order.getPaymentId() != null ? order.getPaymentId().toString() : null)
                .orderDate(order.getOrderDate())
                .shippingDate(order.getShippingDate())
                .deliveryDate(order.getDeliveryDate())
                .trackingNumber(order.getTrackingNumber())
                .shippingMethod(order.getShippingMethod())
                .shippingCost(order.getShippingCost())
                .taxAmount(order.getTaxAmount())
                .discountAmount(order.getDiscountAmount())
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private OrderItemResponse mapToOrderItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .orderItemId(item.getOrderItemId().toString())
                .productId(item.getProductId().toString())
                .productName(item.getProductName())
                .productImageUrl(item.getProductImageUrl())
                .sku(item.getSku())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .discountAmount(item.getDiscountAmount())
                .taxAmount(item.getTaxAmount())
                .isReviewed(item.isReviewed())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }
}
