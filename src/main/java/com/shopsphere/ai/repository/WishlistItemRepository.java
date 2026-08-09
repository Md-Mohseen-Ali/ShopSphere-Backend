package com.shopsphere.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere.ai.entity.WishlistItem;

public interface WishlistItemRepository
        extends JpaRepository<WishlistItem, Long> {

    List<WishlistItem>
            findByUser_UserIdOrderByCreatedAtDesc(
                    Long userId
            );

    Optional<WishlistItem>
            findByUser_UserIdAndProduct_ProductId(
                    Long userId,
                    Long productId
            );

    boolean existsByUser_UserIdAndProduct_ProductId(
            Long userId,
            Long productId
    );
}