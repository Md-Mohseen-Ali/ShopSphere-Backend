package com.shopsphere.ai.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.wishlist.WishlistItemResponse;
import com.shopsphere.ai.entity.Product;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.entity.WishlistItem;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.ProductRepository;
import com.shopsphere.ai.repository.UserRepository;
import com.shopsphere.ai.repository.WishlistItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistItemRepository wishlistItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public WishlistItemResponse add(Long productId) {

        User user = getCurrentUser();

        Product product = productRepository
                .findById(productId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Product not found"
                        )
                );

        boolean alreadyExists =
                wishlistItemRepository
                        .existsByUser_UserIdAndProduct_ProductId(
                                user.getUserId(),
                                productId
                        );

        if (alreadyExists) {
            throw new BadRequestException(
                    "Product is already in wishlist"
            );
        }

        WishlistItem item =
                WishlistItem.builder()
                        .user(user)
                        .product(product)
                        .build();

        return toResponse(
                wishlistItemRepository.save(item)
        );
    }

    @Transactional(readOnly = true)
    public List<WishlistItemResponse> getMyWishlist() {

        User user = getCurrentUser();

        return wishlistItemRepository
                .findByUser_UserIdOrderByCreatedAtDesc(
                        user.getUserId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }
    @Transactional
    public void remove(Long productId) {

        User user = getCurrentUser();

        WishlistItem item =
                wishlistItemRepository
                        .findByUser_UserIdAndProduct_ProductId(
                                user.getUserId(),
                                productId
                        )
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Product is not in wishlist"
                                )
                        );

        wishlistItemRepository.delete(item);
    }
    
    private WishlistItemResponse toResponse(
            WishlistItem item) {

        Product product = item.getProduct();

        return WishlistItemResponse.builder()
                .wishlistItemId(
                        item.getWishlistItemId()
                )
                .productId(
                        product.getProductId()
                )
                .productName(
                        product.getName()
                )
                .price(
                        product.getPrice()
                )
                .imageUrl(
                        product.getImageUrl()
                )
                .status(
                        product.getStatus().name()
                )
                .availableStock(
                        product.getStockQuantity()
                )
                .addedAt(
                        item.getCreatedAt()
                )
                .build();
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