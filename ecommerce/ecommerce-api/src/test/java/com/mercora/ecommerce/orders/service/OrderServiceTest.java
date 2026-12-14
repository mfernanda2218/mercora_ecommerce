package com.mercora.ecommerce.orders.service;

import com.mercora.ecommerce.addresses.entity.Address;
import com.mercora.ecommerce.addresses.repository.AddressRepository;
import com.mercora.ecommerce.cart.entity.Cart;
import com.mercora.ecommerce.cart.entity.CartItem;
import com.mercora.ecommerce.cart.repository.CartRepository;
import com.mercora.ecommerce.checkout.dto.CheckoutSummaryResponse;
import com.mercora.ecommerce.checkout.dto.ShippingOptionDto;
import com.mercora.ecommerce.checkout.service.CheckoutService;
import com.mercora.ecommerce.checkout.service.ShippingService;
import com.mercora.ecommerce.orders.dto.OrderRequest;
import com.mercora.ecommerce.orders.dto.OrderResponse;
import com.mercora.ecommerce.orders.entity.Order;
import com.mercora.ecommerce.orders.entity.OrderStatus;
import com.mercora.ecommerce.orders.exception.OrderValidationException;
import com.mercora.ecommerce.orders.repository.OrderRepository;
import com.mercora.ecommerce.payments.entity.PaymentMethod;
import com.mercora.ecommerce.payments.entity.PaymentStatus;
import com.mercora.ecommerce.payments.repository.PaymentRepository;
import com.mercora.ecommerce.payments.service.PaymentService;
import com.mercora.ecommerce.products.entity.Product;
import com.mercora.ecommerce.products.repository.ProductRepository;
import com.mercora.ecommerce.users.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private AddressRepository addressRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private CheckoutService checkoutService;

    private OrderService orderService;

    private User user;
    private Address address;
    private UUID addressId;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
                orderRepository, paymentRepository, cartRepository, addressRepository,
                productRepository, checkoutService, new PaymentService());

        user = User.builder().id(UUID.randomUUID()).email("cliente@mercora.com").build();

        addressId = UUID.randomUUID();
        address = Address.builder()
                .id(addressId)
                .user(user)
                .street("Av. Paulista")
                .number("1000")
                .city("São Paulo")
                .state("SP")
                .zipCode("01310-100")
                .build();

        product = Product.builder()
                .id(UUID.randomUUID())
                .name("Teclado Mecânico")
                .price(new BigDecimal("200.00"))
                .stock(10)
                .active(true)
                .build();

        CartItem cartItem = CartItem.builder()
                .product(product)
                .quantity(2)
                .build();

        cart = Cart.builder()
                .id(UUID.randomUUID())
                .user(user)
                .items(new ArrayList<>(List.of(cartItem)))
                .build();
    }

    private OrderRequest baseRequest() {
        OrderRequest request = new OrderRequest();
        request.setAddressId(addressId);
        request.setShippingMethod(ShippingService.METHOD_STANDARD);
        request.setPaymentMethod("PIX");
        return request;
    }

    private void stubCheckoutSummary() {
        CheckoutSummaryResponse summary = CheckoutSummaryResponse.builder()
                .cartId(cart.getId())
                .selectedShipping(ShippingOptionDto.builder()
                        .code(ShippingService.METHOD_STANDARD)
                        .name("Entrega Padrão (PAC)")
                        .price(new BigDecimal("15.00"))
                        .build())
                .subtotal(new BigDecimal("400.00"))
                .shippingCost(new BigDecimal("15.00"))
                .total(new BigDecimal("415.00"))
                .build();

        when(checkoutService.calculateSummary(eq(user), any())).thenReturn(summary);
    }

    private void stubOrderPersistence() {
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(addressRepository.findById(addressId)).thenReturn(Optional.of(address));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void shouldRejectInvalidPaymentMethod() {
        OrderRequest request = baseRequest();
        request.setPaymentMethod("CRIPTO");

        assertThrows(OrderValidationException.class, () -> orderService.placeOrder(user, request));
        verifyNoInteractions(cartRepository, orderRepository);
    }

    @Test
    void shouldRejectCreditCardWithInvalidData() {
        OrderRequest request = baseRequest();
        request.setPaymentMethod("CREDIT_CARD");
        request.setCardNumber("123");

        assertThrows(OrderValidationException.class, () -> orderService.placeOrder(user, request));
        verifyNoInteractions(cartRepository, orderRepository);
    }

    @Test
    void shouldCreatePaidOrderReduceStockAndClearCart() {
        stubCheckoutSummary();
        stubOrderPersistence();
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.placeOrder(user, baseRequest());

        assertEquals(OrderStatus.PAID, response.getStatus());
        assertEquals(new BigDecimal("415.00"), response.getTotal());
        assertNotNull(response.getPayment());
        assertEquals(PaymentStatus.APPROVED, response.getPayment().getStatus());
        assertEquals(PaymentMethod.PIX, response.getPayment().getMethod());
        assertEquals(1, response.getItems().size());
        assertEquals("Teclado Mecânico", response.getItems().get(0).getProductName());

        assertEquals(8, product.getStock());
        assertTrue(cart.getItems().isEmpty());
        verify(productRepository).save(product);
    }

    @Test
    void shouldNotReduceStockWhenPaymentDeclined() {
        stubCheckoutSummary();
        stubOrderPersistence();

        OrderRequest request = baseRequest();
        request.setPaymentMethod("CREDIT_CARD");
        request.setCardNumber("4111111111110000");
        request.setCardHolder("Maria Silva");
        request.setCardExpiry("12/28");
        request.setCardCvv("123");

        OrderResponse response = orderService.placeOrder(user, request);

        assertEquals(OrderStatus.PAYMENT_FAILED, response.getStatus());
        assertEquals(PaymentStatus.DECLINED, response.getPayment().getStatus());
        assertEquals(10, product.getStock());
        assertFalse(cart.getItems().isEmpty());
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldRejectOrderWhenCartIsEmpty() {
        stubCheckoutSummary();
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.empty());

        assertThrows(OrderValidationException.class, () -> orderService.placeOrder(user, baseRequest()));
    }

    @Test
    void shouldNotReturnOrderOfAnotherUser() {
        Order order = Order.builder()
                .id(UUID.randomUUID())
                .user(user)
                .build();
        when(orderRepository.findByIdAndUserId(order.getId(), user.getId()))
                .thenReturn(Optional.empty());

        assertThrows(OrderValidationException.class,
                () -> orderService.getOrderById(user, order.getId()));
    }

    @Test
    void shouldUpdateOrderStatusForAdmin() {
        Order order = Order.builder()
                .id(UUID.randomUUID())
                .user(user)
                .address(address)
                .status(OrderStatus.PAID)
                .subtotal(new BigDecimal("400.00"))
                .shippingCost(new BigDecimal("15.00"))
                .total(new BigDecimal("415.00"))
                .items(new ArrayList<>())
                .build();

        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        com.mercora.ecommerce.orders.dto.UpdateOrderStatusRequest request =
                new com.mercora.ecommerce.orders.dto.UpdateOrderStatusRequest();
        request.setStatus("shipped");

        com.mercora.ecommerce.orders.dto.AdminOrderResponse response =
                orderService.updateOrderStatus(order.getId(), request);

        assertEquals(OrderStatus.SHIPPED, response.getStatus());
        assertEquals("cliente@mercora.com", response.getCustomerEmail());
        verify(orderRepository).save(order);
    }

    @Test
    void shouldRejectInvalidOrderStatusForAdmin() {
        Order order = Order.builder().id(UUID.randomUUID()).user(user).build();
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        com.mercora.ecommerce.orders.dto.UpdateOrderStatusRequest request =
                new com.mercora.ecommerce.orders.dto.UpdateOrderStatusRequest();
        request.setStatus("FOO");

        assertThrows(OrderValidationException.class,
                () -> orderService.updateOrderStatus(order.getId(), request));
    }

    @Test
    void shouldReturnUserOrders() {
        Order order = Order.builder()
                .id(UUID.randomUUID())
                .user(user)
                .address(address)
                .status(OrderStatus.PAID)
                .subtotal(new BigDecimal("400.00"))
                .shippingCost(new BigDecimal("15.00"))
                .total(new BigDecimal("415.00"))
                .items(new ArrayList<>())
                .build();

        when(orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()))
                .thenReturn(List.of(order));
        when(paymentRepository.findByOrderId(order.getId())).thenReturn(Optional.empty());

        List<OrderResponse> orders = orderService.getUserOrders(user);

        assertEquals(1, orders.size());
        assertEquals(OrderStatus.PAID, orders.get(0).getStatus());
        assertNull(orders.get(0).getPayment());
    }
}
