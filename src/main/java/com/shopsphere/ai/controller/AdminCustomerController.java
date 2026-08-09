package com.shopsphere.ai.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.admin.CustomerResponse;
import com.shopsphere.ai.service.AdminCustomerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/customers")
@RequiredArgsConstructor
public class AdminCustomerController {

    private final AdminCustomerService adminCustomerService;

    @GetMapping
    public ResponseEntity<Page<CustomerResponse>> getCustomers(
            Pageable pageable) {

        return ResponseEntity.ok(
                adminCustomerService.getCustomers(pageable)
        );
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                adminCustomerService.getCustomer(userId)
        );
    }
    
    @PatchMapping("/{userId}/block")
    public ResponseEntity<CustomerResponse> blockCustomer(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                adminCustomerService.blockCustomer(userId)
        );
    }

    @PatchMapping("/{userId}/unblock")
    public ResponseEntity<CustomerResponse> unblockCustomer(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                adminCustomerService.unblockCustomer(userId)
        );
    }
}