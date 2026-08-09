package com.shopsphere.ai.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.wishlist.WishlistItemResponse;
import com.shopsphere.ai.service.WishlistService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping("/products/{productId}")
    public ResponseEntity<WishlistItemResponse> add(
            @PathVariable Long productId) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(wishlistService.add(productId));
    }

    @GetMapping
    public ResponseEntity<List<WishlistItemResponse>>
            getMyWishlist() {

        return ResponseEntity.ok(
                wishlistService.getMyWishlist()
        );
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<Void> remove(
            @PathVariable Long productId) {

        wishlistService.remove(productId);

        return ResponseEntity.noContent().build();
    }
}