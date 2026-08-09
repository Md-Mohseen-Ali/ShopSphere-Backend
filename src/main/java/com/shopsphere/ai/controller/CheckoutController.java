package com.shopsphere.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.checkout.CheckoutSummaryResponse;
import com.shopsphere.ai.service.CheckoutService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @GetMapping("/summary")
    public ResponseEntity<CheckoutSummaryResponse>
            getSummary(
                    @RequestParam Long addressId) {

        return ResponseEntity.ok(
                checkoutService.getSummary(addressId)
        );
    }
}