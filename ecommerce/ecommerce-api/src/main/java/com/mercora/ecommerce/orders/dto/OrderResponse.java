package com.mercora.ecommerce.orders.dto;

import com.mercora.ecommerce.addresses.entity.Address;
import com.mercora.ecommerce.orders.entity.OrderStatus;
import com.mercora.ecommerce.payments.dto.PaymentResponse;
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
public class OrderResponse {
    private UUID id;
    private OrderStatus status;
    private List<OrderItemResponse> items;
    private Address address;
    private String shippingMethod;
    private String shippingName;
    private BigDecimal subtotal;
    private BigDecimal shippingCost;
    private BigDecimal total;
    private PaymentResponse payment;
    private LocalDateTime createdAt;
}
