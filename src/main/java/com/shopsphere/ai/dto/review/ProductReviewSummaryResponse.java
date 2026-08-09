package com.shopsphere.ai.dto.review;

import java.math.BigDecimal;
import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProductReviewSummaryResponse {

    private Long productId;

    private long totalReviews;

    private BigDecimal averageRating;

    private List<ReviewResponse> reviews;
}