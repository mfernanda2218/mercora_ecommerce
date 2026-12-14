package com.mercora.ecommerce.admin.controller;

import com.mercora.ecommerce.auth.dto.MessageResponse;
import com.mercora.ecommerce.orders.dto.AdminOrderResponse;
import com.mercora.ecommerce.orders.dto.UpdateOrderStatusRequest;
import com.mercora.ecommerce.orders.exception.OrderValidationException;
import com.mercora.ecommerce.orders.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<List<AdminOrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrdersAdmin());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(orderService.getAdminOrderById(id));
        } catch (OrderValidationException ex) {
            return ResponseEntity.status(404).body(new MessageResponse(ex.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable UUID id,
                                               @Valid @RequestBody UpdateOrderStatusRequest request) {
        try {
            return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
        } catch (OrderValidationException ex) {
            return ResponseEntity.badRequest().body(new MessageResponse(ex.getMessage()));
        }
    }
}
