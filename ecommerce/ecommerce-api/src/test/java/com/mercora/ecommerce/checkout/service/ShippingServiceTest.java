package com.mercora.ecommerce.checkout.service;

import com.mercora.ecommerce.addresses.entity.Address;
import com.mercora.ecommerce.checkout.dto.ShippingOptionDto;
import com.mercora.ecommerce.checkout.exception.CheckoutValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShippingServiceTest {

    private final ShippingService shippingService = new ShippingService();

    @Test
    void shouldChargeStandardShippingBelowThresholdInSoutheast() {
        Address spAddress = Address.builder().state("SP").build();

        List<ShippingOptionDto> options = shippingService.getAvailableOptions(new BigDecimal("150.00"), spAddress);

        ShippingOptionDto standard = options.stream()
                .filter(o -> o.getCode().equals(ShippingService.METHOD_STANDARD))
                .findFirst()
                .orElseThrow();

        assertEquals(new BigDecimal("15.00"), standard.getPrice());
        assertEquals(5, standard.getEstimatedDays());
    }

    @Test
    void shouldApplyFreeStandardShippingAboveThreshold() {
        Address spAddress = Address.builder().state("SP").build();

        ShippingOptionDto standard = shippingService.resolveShippingOption(
                ShippingService.METHOD_STANDARD,
                new BigDecimal("350.00"),
                spAddress);

        assertEquals(new BigDecimal("0.00"), standard.getPrice());
    }

    @Test
    void shouldThrowWhenShippingMethodIsInvalid() {
        Address spAddress = Address.builder().state("SP").build();

        assertThrows(CheckoutValidationException.class, () ->
                shippingService.resolveShippingOption("DRONE", new BigDecimal("100.00"), spAddress));
    }
}
