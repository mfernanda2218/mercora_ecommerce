package com.mercora.ecommerce.checkout.dto;

import com.mercora.ecommerce.addresses.entity.Address;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class CheckoutSummaryResponse {
    private UUID cartId;
    private List<CheckoutItemDto> items;
    private Address address;
    private ShippingOptionDto selectedShipping;
    private BigDecimal subtotal;
    private BigDecimal shippingCost;
    private BigDecimal total;
}
