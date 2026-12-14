package com.mercora.ecommerce.orders.controller;

import com.mercora.ecommerce.auth.dto.MessageResponse;
import com.mercora.ecommerce.orders.dto.OrderRequest;
import com.mercora.ecommerce.orders.dto.OrderResponse;
import com.mercora.ecommerce.orders.dto.OrderStatsResponse;
import com.mercora.ecommerce.orders.exception.OrderValidationException;
import com.mercora.ecommerce.orders.service.OrderService;
import com.mercora.ecommerce.users.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (User) auth.getPrincipal();
    }

    @PostMapping
    public ResponseEntity<?> placeOrder(@Valid @RequestBody OrderRequest request) {
        try {
            OrderResponse order = orderService.placeOrder(getAuthenticatedUser(), request);
            return ResponseEntity.ok(order);
        } catch (OrderValidationException ex) {
            return ResponseEntity.badRequest().body(new MessageResponse(ex.getMessage()));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<OrderStatsResponse> getOrderStats() {
        return ResponseEntity.ok(orderService.getOrderStats(getAuthenticatedUser()));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders() {
        return ResponseEntity.ok(orderService.getUserOrders(getAuthenticatedUser()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(orderService.getOrderById(getAuthenticatedUser(), id));
        } catch (OrderValidationException ex) {
            return ResponseEntity.status(404).body(new MessageResponse(ex.getMessage()));
        }
    }
}
