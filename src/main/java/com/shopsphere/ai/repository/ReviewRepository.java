package com.shopsphere.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere.ai.entity.Review;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {

    List<Review>
            findByProduct_ProductIdOrderByCreatedAtDesc(
                    Long productId
            );

    Optional<Review>
            findByUser_UserIdAndProduct_ProductId(
                    Long userId,
                    Long productId
            );

    boolean existsByUser_UserIdAndProduct_ProductId(
            Long userId,
            Long productId
    );
}