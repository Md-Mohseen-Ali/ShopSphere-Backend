package com.shopsphere.ai.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import com.shopsphere.ai.dto.product.ProductResponse;
import com.shopsphere.ai.entity.Product;
import com.shopsphere.ai.entity.ProductView;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.ProductStatus;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.mapper.ProductMapper;
import com.shopsphere.ai.repository.ProductRepository;
import com.shopsphere.ai.repository.ProductViewRepository;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final ProductViewRepository productViewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductMapper productMapper;

    @Transactional(readOnly = true)
    public List<ProductResponse> getRecommendations() {

        var authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(
                        authentication.getPrincipal())) {

            return Collections.emptyList();
        }

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"
                        )
                );

        List<ProductView> views =
                productViewRepository
                        .findTop20ByUser_UserIdOrderByViewedAtDesc(
                                user.getUserId()
                        );

        if (views.isEmpty()) {
            return getPopularProducts();
        }

        // Count how many views each category received.
        Map<Long, Long> categoryViewCounts =
                views.stream()
                        .collect(
                                Collectors.groupingBy(
                                        view ->
                                                view.getProduct()
                                                        .getCategory()
                                                        .getCategoryId(),
                                        Collectors.counting()
                                )
                        );

        // Category with the highest number of views.
        Long favouriteCategoryId =
                categoryViewCounts
                        .entrySet()
                        .stream()
                        .max(
                                Map.Entry
                                        .comparingByValue()
                        )
                        .orElseThrow()
                        .getKey();

        // Products already viewed by this customer.
        List<Long> viewedProductIds =
                views.stream()
                        .map(view ->
                                view.getProduct()
                                        .getProductId()
                        )
                        .distinct()
                        .toList();

        List<Product> recommendations =
                productRepository
                        .findTop10ByCategory_CategoryIdAndStatusAndProductIdNotIn(
                                favouriteCategoryId,
                                ProductStatus.ACTIVE,
                                viewedProductIds
                        );

        return recommendations.stream()
                .map(productMapper::toResponse)
                .toList();
    }
    
    private List<ProductResponse> getPopularProducts() {

        List<Object[]> popular =
                productViewRepository
                        .findPopularProductIds(
                                ProductStatus.ACTIVE,
                                PageRequest.of(0, 10)
                        );

        List<Long> productIds =
                popular.stream()
                        .map(row -> (Long) row[0])
                        .toList();

        if (productIds.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Product> productsById =
                productRepository
                        .findAllById(productIds)
                        .stream()
                        .collect(
                                Collectors.toMap(
                                        Product::getProductId,
                                        product -> product
                                )
                        );

        return productIds.stream()
                .map(productsById::get)
                .filter(product -> product != null)
                .map(productMapper::toResponse)
                .toList();
    }
}