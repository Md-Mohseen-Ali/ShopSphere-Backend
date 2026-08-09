package com.shopsphere.ai.controller;

import java.security.Principal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.admin.ReactivationAdminResponse;
import com.shopsphere.ai.dto.admin.ReactivationReviewRequest;
import com.shopsphere.ai.service.AdminReactivationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/reactivation-requests")
@RequiredArgsConstructor
public class AdminReactivationController {

    private final AdminReactivationService
            adminReactivationService;

    @GetMapping
    public ResponseEntity<Page<ReactivationAdminResponse>>
            getPendingRequests(Pageable pageable) {

        return ResponseEntity.ok(
                adminReactivationService
                    .getPendingRequests(pageable)
        );
    }

    @PatchMapping("/{requestId}/approve")
    public ResponseEntity<ReactivationAdminResponse> approve(
            @PathVariable Long requestId,
            Principal principal,
            @Valid @RequestBody ReactivationReviewRequest request) {

        return ResponseEntity.ok(
                adminReactivationService.approve(
                        requestId,
                        principal.getName(),
                        request
                )
        );
    }

    @PatchMapping("/{requestId}/reject")
    public ResponseEntity<ReactivationAdminResponse> reject(
            @PathVariable Long requestId,
            Principal principal,
            @Valid @RequestBody ReactivationReviewRequest request) {

        return ResponseEntity.ok(
                adminReactivationService.reject(
                        requestId,
                        principal.getName(),
                        request
                )
        );
    }
}