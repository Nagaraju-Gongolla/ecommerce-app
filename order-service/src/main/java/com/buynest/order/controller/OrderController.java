package com.buynest.order.controller;

import com.buynest.dto.ApiResponse;
import com.buynest.dto.order.OrderRequest;
import com.buynest.dto.order.OrderResponse;
import com.buynest.order.service.OrderService;
import com.buynest.order.entity.Order;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody OrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created successfully", response));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable String orderId) {
        OrderResponse response = orderService.getOrderById(orderId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByNumber(@PathVariable String orderNumber) {
        OrderResponse response = orderService.getOrderByNumber(orderNumber);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByUserId(@PathVariable String userId) {
        List<OrderResponse> response = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByStatus(@PathVariable String status) {
        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
        List<OrderResponse> response = orderService.getOrdersByStatus(orderStatus);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getRecentOrders(
            @RequestParam(defaultValue = "10") int limit) {
        List<OrderResponse> response = orderService.getRecentOrders(limit);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByDateRange(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {
        List<OrderResponse> response = orderService.getOrdersByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{orderId}/total")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateOrderTotal(@PathVariable String orderId) {
        BigDecimal total = orderService.calculateOrderTotal(orderId);
        return ResponseEntity.ok(ApiResponse.success(total));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable String orderId,
            @RequestParam String status) {
        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
        OrderResponse response = orderService.updateOrderStatus(orderId, orderStatus);
        return ResponseEntity.ok(ApiResponse.success("Order status updated", response));
    }

    @PatchMapping("/{orderId}/tracking")
    public ResponseEntity<ApiResponse<OrderResponse>> addTrackingNumber(
            @PathVariable String orderId,
            @RequestParam String trackingNumber) {
        OrderResponse response = orderService.addTrackingNumber(orderId, trackingNumber);
        return ResponseEntity.ok(ApiResponse.success("Tracking number added", response));
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable String orderId) {
        OrderResponse response = orderService.cancelOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success("Order cancelled", response));
    }

    @PatchMapping("/{orderId}/payment")
    public ResponseEntity<ApiResponse<OrderResponse>> updatePaymentId(
            @PathVariable String orderId,
            @RequestParam String paymentId) {
        OrderResponse response = orderService.updatePaymentId(orderId, paymentId);
        return ResponseEntity.ok(ApiResponse.success("Payment ID updated", response));
    }
}