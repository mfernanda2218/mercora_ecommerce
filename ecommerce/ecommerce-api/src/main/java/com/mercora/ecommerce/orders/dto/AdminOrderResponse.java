package com.mercora.ecommerce.orders.dto;

import com.mercora.ecommerce.orders.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminOrderResponse {
    private UUID id;
    private OrderStatus status;
    private String customerName;
    private String customerEmail;
    private List<OrderItemResponse> items;
    private String shippingName;
    private BigDecimal subtotal;
    private BigDecimal shippingCost;
    private BigDecimal total;
    private LocalDateTime createdAt;
}
