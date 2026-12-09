package com.mercora.ecommerce.checkout.service;

import com.mercora.ecommerce.addresses.entity.Address;
import com.mercora.ecommerce.checkout.dto.ShippingOptionDto;
import com.mercora.ecommerce.checkout.exception.CheckoutValidationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ShippingService {

    public static final String METHOD_STANDARD = "STANDARD";
    public static final String METHOD_EXPRESS = "EXPRESS";
    public static final String METHOD_PICKUP = "PICKUP";

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("300.00");
    private static final BigDecimal STANDARD_COST = new BigDecimal("15.00");
    private static final BigDecimal EXPRESS_COST = new BigDecimal("32.00");
    private static final BigDecimal EXPRESS_DISCOUNT_COST = new BigDecimal("19.00");

    public List<ShippingOptionDto> getAvailableOptions(BigDecimal subtotal, Address address) {
        boolean qualifiesFreeStandard = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0;
        boolean distantRegion = address != null && address.getState() != null
                && !List.of("SP", "RJ", "MG", "PR", "SC", "RS").contains(address.getState().toUpperCase());

        BigDecimal regionalSurcharge = distantRegion ? new BigDecimal("8.00") : BigDecimal.ZERO;

        BigDecimal standardPrice = qualifiesFreeStandard
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : STANDARD_COST.add(regionalSurcharge).setScale(2, RoundingMode.HALF_UP);

        BigDecimal expressBase = qualifiesFreeStandard ? EXPRESS_DISCOUNT_COST : EXPRESS_COST;
        BigDecimal expressPrice = expressBase.add(regionalSurcharge).setScale(2, RoundingMode.HALF_UP);

        return List.of(
                ShippingOptionDto.builder()
                        .code(METHOD_STANDARD)
                        .name("Entrega Padrão (PAC)")
                        .description(qualifiesFreeStandard
                                ? "Frete grátis para compras acima de R$ 300,00"
                                : "Entrega econômica com rastreamento")
                        .estimatedDays(distantRegion ? 8 : 5)
                        .price(standardPrice)
                        .build(),
                ShippingOptionDto.builder()
                        .code(METHOD_EXPRESS)
                        .name("Entrega Expressa (SEDEX)")
                        .description("Envio prioritário com prazo reduzido")
                        .estimatedDays(distantRegion ? 3 : 2)
                        .price(expressPrice)
                        .build(),
                ShippingOptionDto.builder()
                        .code(METHOD_PICKUP)
                        .name("Retirada na Loja")
                        .description("Disponível para retirada em até 24h")
                        .estimatedDays(1)
                        .price(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                        .build()
        );
    }

    public ShippingOptionDto resolveShippingOption(String methodCode, BigDecimal subtotal, Address address) {
        String normalizedCode = (methodCode == null || methodCode.isBlank())
                ? METHOD_STANDARD
                : methodCode.trim().toUpperCase();

        return getAvailableOptions(subtotal, address).stream()
                .filter(option -> option.getCode().equals(normalizedCode))
                .findFirst()
                .orElseThrow(() -> new CheckoutValidationException("Modalidade de frete inválida: " + methodCode));
    }
}
