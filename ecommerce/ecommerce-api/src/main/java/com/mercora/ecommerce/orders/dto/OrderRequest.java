package com.mercora.ecommerce.orders.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class OrderRequest {

    @NotNull(message = "Endereço de entrega é obrigatório")
    private UUID addressId;

    private String shippingMethod;

    @NotBlank(message = "Forma de pagamento é obrigatória")
    private String paymentMethod;

    private String cardNumber;

    private String cardHolder;

    private String cardExpiry;

    private String cardCvv;
}
