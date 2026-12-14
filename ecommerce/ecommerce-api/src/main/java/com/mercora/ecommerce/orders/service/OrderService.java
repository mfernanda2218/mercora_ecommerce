package com.mercora.ecommerce.orders.service;

import com.mercora.ecommerce.addresses.entity.Address;
import com.mercora.ecommerce.addresses.repository.AddressRepository;
import com.mercora.ecommerce.cart.entity.Cart;
import com.mercora.ecommerce.cart.entity.CartItem;
import com.mercora.ecommerce.cart.repository.CartRepository;
import com.mercora.ecommerce.checkout.dto.CheckoutSummaryRequest;
import com.mercora.ecommerce.checkout.dto.CheckoutSummaryResponse;
import com.mercora.ecommerce.checkout.service.CheckoutService;
import com.mercora.ecommerce.orders.dto.AdminOrderResponse;
import com.mercora.ecommerce.orders.dto.OrderItemResponse;
import com.mercora.ecommerce.orders.dto.OrderRequest;
import com.mercora.ecommerce.orders.dto.OrderResponse;
import com.mercora.ecommerce.orders.dto.OrderStatsResponse;
import com.mercora.ecommerce.orders.dto.UpdateOrderStatusRequest;
import com.mercora.ecommerce.orders.entity.Order;
import com.mercora.ecommerce.orders.entity.OrderItem;
import com.mercora.ecommerce.orders.entity.OrderStatus;
import com.mercora.ecommerce.orders.exception.OrderValidationException;
import com.mercora.ecommerce.orders.repository.OrderRepository;
import com.mercora.ecommerce.payments.dto.PaymentResponse;
import com.mercora.ecommerce.payments.entity.Payment;
import com.mercora.ecommerce.payments.entity.PaymentMethod;
import com.mercora.ecommerce.payments.entity.PaymentStatus;
import com.mercora.ecommerce.payments.repository.PaymentRepository;
import com.mercora.ecommerce.payments.service.PaymentService;
import com.mercora.ecommerce.products.entity.Product;
import com.mercora.ecommerce.products.repository.ProductRepository;
import com.mercora.ecommerce.users.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import static java.util.Set.of;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final CheckoutService checkoutService;
    private final PaymentService paymentService;

    @Transactional
    public OrderResponse placeOrder(User user, OrderRequest request) {
        PaymentMethod paymentMethod = resolvePaymentMethod(request.getPaymentMethod());
        validateCardData(paymentMethod, request);

        CheckoutSummaryRequest summaryRequest = new CheckoutSummaryRequest();
        summaryRequest.setAddressId(request.getAddressId());
        summaryRequest.setShippingMethod(request.getShippingMethod());
        CheckoutSummaryResponse summary = checkoutService.calculateSummary(user, summaryRequest);

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new OrderValidationException("Carrinho não encontrado"));
        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new OrderValidationException("Endereço de entrega inválido"));

        Order order = Order.builder()
                .user(user)
                .address(address)
                .status(OrderStatus.PENDING)
                .shippingMethod(summary.getSelectedShipping().getCode())
                .shippingName(summary.getSelectedShipping().getName())
                .subtotal(summary.getSubtotal())
                .shippingCost(summary.getShippingCost())
                .total(summary.getTotal())
                .build();

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            BigDecimal unitPrice = product.getPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal itemSubtotal = unitPrice
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            order.getItems().add(OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productName(product.getName())
                    .unitPrice(unitPrice)
                    .quantity(cartItem.getQuantity())
                    .subtotal(itemSubtotal)
                    .build());
        }

        Order savedOrder = orderRepository.save(order);

        Payment payment = Payment.builder()
                .order(savedOrder)
                .method(paymentMethod)
                .amount(savedOrder.getTotal())
                .build();
        paymentService.simulatePayment(payment, request.getCardNumber());
        paymentRepository.save(payment);

        if (payment.getStatus() == PaymentStatus.APPROVED) {
            confirmOrder(savedOrder, cart);
        } else {
            savedOrder.setStatus(OrderStatus.PAYMENT_FAILED);
            orderRepository.save(savedOrder);
        }

        return toOrderResponse(savedOrder, payment);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getUserOrders(User user) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(order -> toOrderResponse(order,
                        paymentRepository.findByOrderId(order.getId()).orElse(null)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> getAllOrdersAdmin() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toAdminOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminOrderResponse getAdminOrderById(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderValidationException("Pedido não encontrado"));
        return toAdminOrderResponse(order);
    }

    @Transactional
    public AdminOrderResponse updateOrderStatus(UUID orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderValidationException("Pedido não encontrado"));

        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(request.getStatus().trim().toUpperCase());
        } catch (Exception e) {
            throw new OrderValidationException("Status de pedido inválido: " + request.getStatus());
        }

        order.setStatus(newStatus);
        orderRepository.save(order);
        return toAdminOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderStatsResponse getOrderStats(User user) {
        return OrderStatsResponse.builder()
                .totalOrders(orderRepository.countByUserId(user.getId()))
                .inProgressOrders(orderRepository.countByUserIdAndStatusIn(user.getId(),
                        of(OrderStatus.PENDING, OrderStatus.PAID, OrderStatus.PROCESSING, OrderStatus.SHIPPED)))
                .deliveredOrders(orderRepository.countByUserIdAndStatus(user.getId(), OrderStatus.DELIVERED))
                .build();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(User user, UUID orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new OrderValidationException("Pedido não encontrado"));
        return toOrderResponse(order, paymentRepository.findByOrderId(order.getId()).orElse(null));
    }

    private void confirmOrder(Order order, Cart cart) {
        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }

        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private PaymentMethod resolvePaymentMethod(String rawMethod) {
        try {
            return PaymentMethod.valueOf(rawMethod.trim().toUpperCase());
        } catch (Exception e) {
            throw new OrderValidationException("Forma de pagamento inválida: " + rawMethod);
        }
    }

    private void validateCardData(PaymentMethod method, OrderRequest request) {
        if (method != PaymentMethod.CREDIT_CARD) {
            return;
        }
        if (request.getCardNumber() == null || !request.getCardNumber().matches("^\\d{16}$")) {
            throw new OrderValidationException("Número do cartão inválido");
        }
        if (request.getCardHolder() == null || request.getCardHolder().isBlank()) {
            throw new OrderValidationException("Nome do titular do cartão é obrigatório");
        }
        if (request.getCardExpiry() == null || !request.getCardExpiry().matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
            throw new OrderValidationException("Validade do cartão inválida (use MM/AA)");
        }
        if (request.getCardCvv() == null || !request.getCardCvv().matches("^\\d{3,4}$")) {
            throw new OrderValidationException("CVV do cartão inválido");
        }
    }

    private OrderResponse toOrderResponse(Order order, Payment payment) {
        return OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .items(order.getItems().stream().map(this::toOrderItemResponse).toList())
                .address(order.getAddress())
                .shippingMethod(order.getShippingMethod())
                .shippingName(order.getShippingName())
                .subtotal(order.getSubtotal())
                .shippingCost(order.getShippingCost())
                .total(order.getTotal())
                .payment(payment != null ? toPaymentResponse(payment) : null)
                .createdAt(order.getCreatedAt())
                .build();
    }

    private AdminOrderResponse toAdminOrderResponse(Order order) {
        User customer = order.getUser();
        String customerName = customer != null
                ? (customer.getFirstName() + " " + customer.getLastName()).trim()
                : "";

        return AdminOrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .customerName(customerName)
                .customerEmail(customer != null ? customer.getEmail() : null)
                .items(order.getItems().stream().map(this::toOrderItemResponse).toList())
                .shippingName(order.getShippingName())
                .subtotal(order.getSubtotal())
                .shippingCost(order.getShippingCost())
                .total(order.getTotal())
                .createdAt(order.getCreatedAt())
                .build();
    }

    private OrderItemResponse toOrderItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .productId(item.getProduct().getId())
                .productName(item.getProductName())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }

    private PaymentResponse toPaymentResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .method(payment.getMethod())
                .status(payment.getStatus())
                .amount(payment.getAmount())
                .transactionId(payment.getTransactionId())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
