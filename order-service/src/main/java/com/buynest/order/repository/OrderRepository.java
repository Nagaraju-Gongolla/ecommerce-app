package com.buynest.order.repository;

import com.buynest.order.entity.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByUserId(UUID userId);
    List<Order> findByUserIdOrderByOrderDateDesc(UUID userId);
    List<Order> findByStatus(Order.OrderStatus status);
    List<Order> findByStatusString(String status);
    Optional<Order> findByOrderNumber(String orderNumber);
    List<Order> findTop10ByOrderByOrderDateDesc();
    List<Order> findTopByOrderByOrderDateDesc(Pageable pageable);
    List<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
}
