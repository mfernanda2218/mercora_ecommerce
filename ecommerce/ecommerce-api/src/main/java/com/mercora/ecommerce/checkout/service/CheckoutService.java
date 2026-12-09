package com.mercora.ecommerce.checkout.service;

import com.mercora.ecommerce.addresses.entity.Address;
import com.mercora.ecommerce.addresses.repository.AddressRepository;
import com.mercora.ecommerce.cart.entity.Cart;
import com.mercora.ecommerce.cart.entity.CartItem;
import com.mercora.ecommerce.cart.repository.CartRepository;
import com.mercora.ecommerce.checkout.dto.CheckoutItemDto;
import com.mercora.ecommerce.checkout.dto.CheckoutSummaryRequest;
import com.mercora.ecommerce.checkout.dto.CheckoutSummaryResponse;
import com.mercora.ecommerce.checkout.dto.ShippingOptionDto;
import com.mercora.ecommerce.checkout.exception.CheckoutValidationException;
import com.mercora.ecommerce.products.entity.Product;
import com.mercora.ecommerce.products.entity.ProductImage;
import com.mercora.ecommerce.users.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final ShippingService shippingService;

    @Transactional(readOnly = true)
    public List<ShippingOptionDto> getShippingOptions(User user, UUID addressId) {
        Cart cart = loadValidatedCart(user);
        Address address = loadValidatedAddress(user, addressId);
        BigDecimal subtotal = calculateSubtotal(cart);
        return shippingService.getAvailableOptions(subtotal, address);
    }

    @Transactional(readOnly = true)
    public CheckoutSummaryResponse calculateSummary(User user, CheckoutSummaryRequest request) {
        Cart cart = loadValidatedCart(user);
        Address address = loadValidatedAddress(user, request.getAddressId());

        List<CheckoutItemDto> itemDtos = cart.getItems().stream()
                .map(this::toCheckoutItemDto)
                .toList();

        BigDecimal subtotal = itemDtos.stream()
                .map(CheckoutItemDto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        ShippingOptionDto selectedShipping = shippingService.resolveShippingOption(
                request.getShippingMethod(), subtotal, address);

        BigDecimal shippingCost = selectedShipping.getPrice().setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(shippingCost).setScale(2, RoundingMode.HALF_UP);

        return CheckoutSummaryResponse.builder()
                .cartId(cart.getId())
                .items(itemDtos)
                .address(address)
                .selectedShipping(selectedShipping)
                .subtotal(subtotal)
                .shippingCost(shippingCost)
                .total(total)
                .build();
    }

    private Cart loadValidatedCart(User user) {
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CheckoutValidationException("Seu carrinho está vazio"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new CheckoutValidationException("Seu carrinho está vazio");
        }

        for (CartItem item : cart.getItems()) {
            validateCartItem(item);
        }

        return cart;
    }

    private void validateCartItem(CartItem item) {
        Product product = item.getProduct();
        if (product == null || !Boolean.TRUE.equals(product.getActive())) {
            String name = product != null ? product.getName() : "desconhecido";
            throw new CheckoutValidationException("O produto \"" + name + "\" não está disponível para compra");
        }
        if (item.getQuantity() == null || item.getQuantity() <= 0) {
            throw new CheckoutValidationException("Quantidade inválida para o produto \"" + product.getName() + "\"");
        }
        if (product.getStock() == null || item.getQuantity() > product.getStock()) {
            throw new CheckoutValidationException("O produto \"" + product.getName() + "\" possui estoque insuficiente");
        }
    }

    private Address loadValidatedAddress(User user, UUID addressId) {
        if (addressId == null) {
            throw new CheckoutValidationException("Endereço de entrega é obrigatório");
        }
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new CheckoutValidationException("Endereço de entrega inválido"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new CheckoutValidationException("Endereço de entrega inválido");
        }
        return address;
    }

    private BigDecimal calculateSubtotal(Cart cart) {
        return cart.getItems().stream()
                .map(item -> item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private CheckoutItemDto toCheckoutItemDto(CartItem item) {
        Product product = item.getProduct();
        BigDecimal unitPrice = product.getPrice().setScale(2, RoundingMode.HALF_UP);
        BigDecimal itemSubtotal = unitPrice
                .multiply(BigDecimal.valueOf(item.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);

        String imageUrl = null;
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            imageUrl = product.getImages().stream()
                    .filter(img -> Boolean.TRUE.equals(img.getIsMain()))
                    .map(ProductImage::getUrl)
                    .findFirst()
                    .orElse(product.getImages().get(0).getUrl());
        }

        return CheckoutItemDto.builder()
                .productId(product.getId())
                .productName(product.getName())
                .imageUrl(imageUrl)
                .unitPrice(unitPrice)
                .quantity(item.getQuantity())
                .availableStock(product.getStock())
                .subtotal(itemSubtotal)
                .build();
    }
}
