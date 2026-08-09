package com.shopsphere.ai.controller;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.customer.AccountResponse;
import com.shopsphere.ai.dto.customer.DeactivateAccountRequest;
import com.shopsphere.ai.service.CustomerAccountService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customer/account")
@RequiredArgsConstructor
public class CustomerAccountController {

    private final CustomerAccountService customerAccountService;

    @PatchMapping("/deactivate")
    public ResponseEntity<AccountResponse> deactivateAccount(
            Principal principal,
            @Valid @RequestBody DeactivateAccountRequest request) {

        return ResponseEntity.ok(
                customerAccountService.deactivateAccount(
                        principal.getName(),
                        request
                )
        );
    }
}