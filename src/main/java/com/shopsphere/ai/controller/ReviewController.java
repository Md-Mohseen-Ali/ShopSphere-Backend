package com.shopsphere.ai.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.review.CreateReviewRequest;
import com.shopsphere.ai.dto.review.ProductReviewSummaryResponse;
import com.shopsphere.ai.dto.review.ReviewResponse;
import com.shopsphere.ai.dto.review.UpdateReviewRequest;
import com.shopsphere.ai.service.ReviewService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/products/{productId}")
    public ResponseEntity<ReviewResponse> create(
            @PathVariable Long productId,
            @Valid @RequestBody
            CreateReviewRequest request) {

        ReviewResponse response =
                reviewService.create(
                        productId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    
    @GetMapping("/products/{productId}")
    public ResponseEntity<ProductReviewSummaryResponse>
            getProductReviews(
                    @PathVariable Long productId) {

        return ResponseEntity.ok(
                reviewService.getProductReviews(productId)
        );
    }
    
    @PatchMapping("/products/{productId}")
    public ResponseEntity<ReviewResponse> update(
            @PathVariable Long productId,
            @Valid @RequestBody
            UpdateReviewRequest request) {

        return ResponseEntity.ok(
                reviewService.update(
                        productId,
                        request
                )
        );
    }
}