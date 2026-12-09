package com.mercora.ecommerce.addresses.controller;

import com.mercora.ecommerce.addresses.dto.AddressRequest;
import com.mercora.ecommerce.addresses.entity.Address;
import com.mercora.ecommerce.addresses.repository.AddressRepository;
import com.mercora.ecommerce.users.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressRepository addressRepository;

    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (User) auth.getPrincipal();
    }

    @GetMapping
    public List<Address> getUserAddresses() {
        return addressRepository.findByUserId(getAuthenticatedUser().getId());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Address> getAddressById(@PathVariable UUID id) {
        User user = getAuthenticatedUser();
        return addressRepository.findById(id)
                .filter(address -> address.getUser().getId().equals(user.getId()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Address> createAddress(@Valid @RequestBody AddressRequest request) {
        User user = getAuthenticatedUser();
        Address address = Address.builder()
                .user(user)
                .street(request.getStreet().trim())
                .number(request.getNumber().trim())
                .complement(request.getComplement() != null ? request.getComplement().trim() : null)
                .neighborhood(request.getNeighborhood().trim())
                .city(request.getCity().trim())
                .state(request.getState().trim().toUpperCase())
                .zipCode(request.getZipCode().trim())
                .country(request.getCountry() != null && !request.getCountry().isBlank()
                        ? request.getCountry().trim()
                        : "Brasil")
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(addressRepository.save(address));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(@PathVariable UUID id) {
        User user = getAuthenticatedUser();
        return addressRepository.findById(id)
                .filter(address -> address.getUser().getId().equals(user.getId()))
                .map(address -> {
                    addressRepository.delete(address);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
