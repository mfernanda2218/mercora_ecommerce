package com.mercora.ecommerce.orders.entity;

public enum OrderStatus {
    PENDING,
    PAID,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    REFUNDED,
    PAYMENT_FAILED
}
