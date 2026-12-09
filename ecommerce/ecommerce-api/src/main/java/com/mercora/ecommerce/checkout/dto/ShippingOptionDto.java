package com.mercora.ecommerce.checkout.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShippingOptionDto {
    private String code;
    private String name;
    private String description;
    private int estimatedDays;
    private BigDecimal price;
}
