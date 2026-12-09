package com.mercora.ecommerce.checkout.service;

import com.mercora.ecommerce.addresses.entity.Address;
import com.mercora.ecommerce.addresses.repository.AddressRepository;
import com.mercora.ecommerce.cart.entity.Cart;
import com.mercora.ecommerce.cart.entity.CartItem;
import com.mercora.ecommerce.cart.repository.CartRepository;
import com.mercora.ecommerce.checkout.dto.CheckoutSummaryRequest;
import com.mercora.ecommerce.checkout.dto.CheckoutSummaryResponse;
import com.mercora.ecommerce.checkout.exception.CheckoutValidationException;
import com.mercora.ecommerce.products.entity.Product;
import com.mercora.ecommerce.users.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private AddressRepository addressRepository;

    private CheckoutService checkoutService;

    private User user;
    private Address address;
    private UUID addressId;

    @BeforeEach
    void setUp() {
        checkoutService = new CheckoutService(cartRepository, addressRepository, new ShippingService());

        UUID userId = UUID.randomUUID();
        user = User.builder().id(userId).email("cliente@mercora.com").build();

        addressId = UUID.randomUUID();
        address = Address.builder()
                .id(addressId)
                .user(user)
                .street("Av. Paulista")
                .number("1000")
                .neighborhood("Bela Vista")
                .city("São Paulo")
                .state("SP")
                .zipCode("01310-100")
                .build();
    }

    @Test
    void shouldRejectEmptyCart() {
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.empty());

        CheckoutSummaryRequest request = new CheckoutSummaryRequest();
        request.setAddressId(addressId);

        assertThrows(CheckoutValidationException.class, () -> checkoutService.calculateSummary(user, request));
    }

    @Test
    void shouldRejectInactiveProduct() {
        Product inactiveProduct = Product.builder()
                .id(UUID.randomUUID())
                .name("Produto Inativo")
                .price(new BigDecimal("100.00"))
                .stock(10)
                .active(false)
                .build();

        Cart cart = Cart.builder()
                .id(UUID.randomUUID())
                .user(user)
                .items(List.of(CartItem.builder().product(inactiveProduct).quantity(1).build()))
                .build();

        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));

        CheckoutSummaryRequest request = new CheckoutSummaryRequest();
        request.setAddressId(addressId);

        assertThrows(CheckoutValidationException.class, () -> checkoutService.calculateSummary(user, request));
    }

    @Test
    void shouldRejectInsufficientStock() {
        Product product = Product.builder()
                .id(UUID.randomUUID())
                .name("Teclado Mecânico")
                .price(new BigDecimal("200.00"))
                .stock(1)
                .active(true)
                .build();

        Cart cart = Cart.builder()
                .id(UUID.randomUUID())
                .user(user)
                .items(List.of(CartItem.builder().product(product).quantity(3).build()))
                .build();

        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));

        CheckoutSummaryRequest request = new CheckoutSummaryRequest();
        request.setAddressId(addressId);

        assertThrows(CheckoutValidationException.class, () -> checkoutService.calculateSummary(user, request));
    }

    @Test
    void shouldRejectAddressOwnedByAnotherUser() {
        User otherUser = User.builder().id(UUID.randomUUID()).email("outro@mercora.com").build();
        Address otherAddress = Address.builder().id(addressId).user(otherUser).state("SP").build();

        Product product = Product.builder()
                .id(UUID.randomUUID())
                .name("Mouse Gamer")
                .price(new BigDecimal("120.00"))
                .stock(5)
                .active(true)
                .build();

        Cart cart = Cart.builder()
                .id(UUID.randomUUID())
                .user(user)
                .items(List.of(CartItem.builder().product(product).quantity(1).build()))
                .build();

        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(addressRepository.findById(addressId)).thenReturn(Optional.of(otherAddress));

        CheckoutSummaryRequest request = new CheckoutSummaryRequest();
        request.setAddressId(addressId);

        assertThrows(CheckoutValidationException.class, () -> checkoutService.calculateSummary(user, request));
    }

    @Test
    void shouldRecalculateSubtotalShippingAndTotalOnBackend() {
        Product product = Product.builder()
                .id(UUID.randomUUID())
                .name("Monitor 27")
                .price(new BigDecimal("125.00"))
                .stock(10)
                .active(true)
                .build();

        Cart cart = Cart.builder()
                .id(UUID.randomUUID())
                .user(user)
                .items(List.of(CartItem.builder().product(product).quantity(2).build()))
                .build();

        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(addressRepository.findById(addressId)).thenReturn(Optional.of(address));

        CheckoutSummaryRequest request = new CheckoutSummaryRequest();
        request.setAddressId(addressId);
        request.setShippingMethod(ShippingService.METHOD_EXPRESS);

        CheckoutSummaryResponse summary = checkoutService.calculateSummary(user, request);

        assertEquals(new BigDecimal("250.00"), summary.getSubtotal());
        assertEquals(new BigDecimal("32.00"), summary.getShippingCost());
        assertEquals(new BigDecimal("282.00"), summary.getTotal());
        assertEquals(ShippingService.METHOD_EXPRESS, summary.getSelectedShipping().getCode());
    }
}
