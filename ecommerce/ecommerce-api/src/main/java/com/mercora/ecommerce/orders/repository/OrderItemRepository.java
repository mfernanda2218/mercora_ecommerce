package com.mercora.ecommerce.orders.repository;

import com.mercora.ecommerce.orders.entity.OrderItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    @Query("SELECT i.product.id, i.productName, SUM(i.quantity) " +
            "FROM OrderItem i " +
            "GROUP BY i.product.id, i.productName " +
            "ORDER BY SUM(i.quantity) DESC")
    List<Object[]> findTopSellingProducts(Pageable pageable);
}
