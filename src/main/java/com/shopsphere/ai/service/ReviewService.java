package com.shopsphere.ai.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import com.shopsphere.ai.dto.review.ProductReviewSummaryResponse;
import com.shopsphere.ai.dto.review.CreateReviewRequest;
import com.shopsphere.ai.dto.review.ReviewResponse;
import com.shopsphere.ai.dto.review.UpdateReviewRequest;
import com.shopsphere.ai.entity.Product;
import com.shopsphere.ai.entity.Review;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.OrderStatus;
import com.shopsphere.ai.enums.PaymentStatus;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.OrderRepository;
import com.shopsphere.ai.repository.ProductRepository;
import com.shopsphere.ai.repository.ReviewRepository;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReviewResponse create(
            Long productId,
            CreateReviewRequest request) {

        User user = getCurrentUser();

        Product product = productRepository
                .findById(productId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Product not found"
                        )
                );

        boolean purchased =
                orderRepository
                        .existsVerifiedPurchase(
                                user.getUserId(),
                                productId,
                                OrderStatus.DELIVERED,
                                PaymentStatus.SUCCESS
                        );

        if (!purchased) {
            throw new BadRequestException(
                    "Product has not been purchased"
            );
        }

        boolean alreadyReviewed =
                reviewRepository
                        .existsByUser_UserIdAndProduct_ProductId(
                                user.getUserId(),
                                productId
                        );

        if (alreadyReviewed) {
            throw new BadRequestException(
                    "Product has already been reviewed"
            );
        }

        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        return toResponse(
                reviewRepository.save(review)
        );
    }
    
    @Transactional(readOnly = true)
    public ProductReviewSummaryResponse getProductReviews(
            Long productId) {

        if (!productRepository.existsById(productId)) {

            throw new BadRequestException(
                    "Product not found"
            );
        }

        List<ReviewResponse> reviews =
                reviewRepository
                        .findByProduct_ProductIdOrderByCreatedAtDesc(
                                productId
                        )
                        .stream()
                        .map(this::toResponse)
                        .toList();

        BigDecimal averageRating =
                reviews.isEmpty()
                        ? BigDecimal.ZERO
                        : BigDecimal.valueOf(
                                reviews.stream()
                                        .mapToInt(
                                                ReviewResponse::getRating
                                        )
                                        .average()
                                        .orElse(0.0)
                        ).setScale(
                                2,
                                RoundingMode.HALF_UP
                        );

        return ProductReviewSummaryResponse.builder()
                .productId(productId)
                .totalReviews(reviews.size())
                .averageRating(averageRating)
                .reviews(reviews)
                .build();
    }
    private ReviewResponse toResponse(
            Review review) {

        return ReviewResponse.builder()
                .reviewId(review.getReviewId())
                .productId(
                        review.getProduct()
                                .getProductId()
                )
                .userId(
                        review.getUser()
                                .getUserId()
                )
                .userName(
                        review.getUser()
                                .getFullName()
                )
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
    
    @Transactional
    public ReviewResponse update(
            Long productId,
            UpdateReviewRequest request) {

        User user = getCurrentUser();

        Review review = reviewRepository
                .findByUser_UserIdAndProduct_ProductId(
                        user.getUserId(),
                        productId
                )
                .orElseThrow(() ->
                        new BadRequestException(
                                "Review not found"
                        )
                );

        review.setRating(request.getRating());
        review.setComment(request.getComment());

        return toResponse(
                reviewRepository.save(review)
        );
    }
    
    private User getCurrentUser() {

        var authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(
                        authentication.getPrincipal())) {

            throw new BadRequestException(
                    "Authentication required"
            );
        }

        String email =
                authentication.getName();

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"
                        )
                );
    }
}