package com.shopsphere.ai.dto.wishlist;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class WishlistItemResponse {

    private Long wishlistItemId;

    private Long productId;

    private String productName;

    private BigDecimal price;

    private String imageUrl;

    private String status;

    private Integer availableStock;

    private LocalDateTime addedAt;
}