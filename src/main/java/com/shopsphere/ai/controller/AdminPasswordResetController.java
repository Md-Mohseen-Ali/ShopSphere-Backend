package com.shopsphere.ai.controller;

import java.security.Principal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.admin.PasswordResetAdminResponse;
import com.shopsphere.ai.dto.admin.PasswordResetReviewRequest;
import com.shopsphere.ai.service.AdminPasswordResetService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/password-reset-requests")
@RequiredArgsConstructor
public class AdminPasswordResetController {

    private final AdminPasswordResetService adminPasswordResetService;

    @GetMapping
    public ResponseEntity<Page<PasswordResetAdminResponse>>
            getPendingRequests(Pageable pageable) {

        return ResponseEntity.ok(
                adminPasswordResetService
                    .getPendingRequests(pageable)
        );
    }

    @PatchMapping("/{resetId}/reject")
    public ResponseEntity<PasswordResetAdminResponse> reject(
            @PathVariable Long resetId,
            Principal principal,
            @Valid @RequestBody PasswordResetReviewRequest request) {

        return ResponseEntity.ok(
                adminPasswordResetService.reject(
                        resetId,
                        principal.getName(),
                        request
                )
        );
    }
    
    @PatchMapping("/{resetId}/approve")
    public ResponseEntity<PasswordResetAdminResponse> approve(
            @PathVariable Long resetId,
            Principal principal,
            @Valid @RequestBody PasswordResetReviewRequest request) {

        return ResponseEntity.ok(
                adminPasswordResetService.approve(
                        resetId,
                        principal.getName(),
                        request
                )
        );
    }
}