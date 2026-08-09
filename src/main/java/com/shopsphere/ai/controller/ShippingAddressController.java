package com.shopsphere.ai.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.address.CreateShippingAddressRequest;
import com.shopsphere.ai.dto.address.ShippingAddressResponse;
import com.shopsphere.ai.service.ShippingAddressService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
@Validated
public class ShippingAddressController {

    private final ShippingAddressService shippingAddressService;

    @PostMapping
    public ResponseEntity<ShippingAddressResponse> create(
            @Valid @RequestBody
            CreateShippingAddressRequest request) {

        ShippingAddressResponse response =
                shippingAddressService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<ShippingAddressResponse>>
            getMyAddresses() {

        

        return ResponseEntity.ok(
                shippingAddressService.getMyAddresses()
        );
    }
}