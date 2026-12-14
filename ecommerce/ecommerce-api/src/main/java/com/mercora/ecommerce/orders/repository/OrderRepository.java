package com.mercora.ecommerce.orders.repository;

import com.mercora.ecommerce.orders.entity.Order;
import com.mercora.ecommerce.orders.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<Order> findByIdAndUserId(UUID id, UUID userId);

    long countByUserId(UUID userId);

    long countByUserIdAndStatusIn(UUID userId, Collection<OrderStatus> statuses);

    long countByUserIdAndStatus(UUID userId, OrderStatus status);
}
