package com.mercora.ecommerce.checkout.controller;

import com.mercora.ecommerce.auth.dto.MessageResponse;
import com.mercora.ecommerce.checkout.dto.CheckoutSummaryRequest;
import com.mercora.ecommerce.checkout.dto.CheckoutSummaryResponse;
import com.mercora.ecommerce.checkout.dto.ShippingOptionDto;
import com.mercora.ecommerce.checkout.exception.CheckoutValidationException;
import com.mercora.ecommerce.checkout.service.CheckoutService;
import com.mercora.ecommerce.users.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (User) auth.getPrincipal();
    }

    @GetMapping("/shipping-options")
    public ResponseEntity<?> getShippingOptions(@RequestParam UUID addressId) {
        try {
            List<ShippingOptionDto> options = checkoutService.getShippingOptions(getAuthenticatedUser(), addressId);
            return ResponseEntity.ok(options);
        } catch (CheckoutValidationException ex) {
            return ResponseEntity.badRequest().body(new MessageResponse(ex.getMessage()));
        }
    }

    @PostMapping("/summary")
    public ResponseEntity<?> getSummary(@RequestBody CheckoutSummaryRequest request) {
        try {
            CheckoutSummaryResponse response = checkoutService.calculateSummary(getAuthenticatedUser(), request);
            return ResponseEntity.ok(response);
        } catch (CheckoutValidationException ex) {
            return ResponseEntity.badRequest().body(new MessageResponse(ex.getMessage()));
        }
    }
}
