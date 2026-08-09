package com.shopsphere.ai.service;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.admin.CreateProductRequest;
import com.shopsphere.ai.dto.admin.UpdateProductRequest;
import com.shopsphere.ai.dto.product.ProductResponse;
import com.shopsphere.ai.entity.Category;
import com.shopsphere.ai.entity.Product;
import com.shopsphere.ai.entity.ProductView;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.ProductStatus;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.mapper.ProductMapper;
import com.shopsphere.ai.repository.CategoryRepository;
import com.shopsphere.ai.repository.ProductRepository;
import com.shopsphere.ai.repository.ProductViewRepository;
import com.shopsphere.ai.repository.UserRepository;
import com.shopsphere.ai.service.image.ProductImageService;
import com.shopsphere.ai.specification.ProductSpecification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final ProductImageService productImageService;
    private final ProductViewRepository productViewRepository;
    private final UserRepository userRepository;

    // =========================================================
    // CREATE PRODUCT
    // =========================================================

    @Transactional
    public ProductResponse create(CreateProductRequest request) {

        String sku = request.getSku()
                .trim()
                .toUpperCase();

        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new BadRequestException(
                    "Product SKU already exists"
            );
        }

        Category category = categoryRepository
                .findById(request.getCategoryId())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Category not found"
                        )
                );

        String imageUrl =
                productImageService.findImageUrl(
                        request.getName(),
                        category.getName()
                );

        Product product = Product.builder()
                .name(request.getName().trim())
                .sku(sku)
                .description(
                        cleanDescription(
                                request.getDescription()
                        )
                )
                .price(request.getPrice())
                .stockQuantity(
                        request.getStockQuantity()
                )
                .category(category)
                .imageUrl(imageUrl)
                .build();

        Product saved =
                productRepository.save(product);

        return productMapper.toResponse(saved);
    }

    // =========================================================
    // CLEAN DESCRIPTION
    // =========================================================

    private String cleanDescription(String description) {

        if (description == null
                || description.isBlank()) {

            return null;
        }

        return description.trim();
    }

    // =========================================================
    // UPDATE PRODUCT
    // =========================================================

    @Transactional
    public ProductResponse update(
            Long productId,
            UpdateProductRequest request) {

        Product product =
                productRepository.findById(productId)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Product not found"
                                )
                        );

        Category category =
                categoryRepository
                        .findById(request.getCategoryId())
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Category not found"
                                )
                        );

        String productName =
                request.getName().trim();

        boolean imageNeedsRefresh =
                product.getImageUrl() == null
                        || product.getImageUrl().isBlank()
                        || !product.getName()
                                .equalsIgnoreCase(productName)
                        || !product.getCategory()
                                .getCategoryId()
                                .equals(category.getCategoryId());

        product.setName(productName);

        product.setDescription(
                cleanDescription(
                        request.getDescription()
                )
        );

        product.setPrice(request.getPrice());

        product.setStockQuantity(
                request.getStockQuantity()
        );

        product.setCategory(category);

        if (imageNeedsRefresh) {

            String imageUrl =
                    productImageService.findImageUrl(
                            productName,
                            category.getName()
                    );

            product.setImageUrl(imageUrl);
        }

        return productMapper.toResponse(product);
    }

    
    @Transactional
    public void deactivate(Long productId) {

        Product product = productRepository
                .findById(productId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Product not found"
                        )
                );

        if (product.getStatus()
                == ProductStatus.INACTIVE) {

            throw new BadRequestException(
                    "Product is already inactive"
            );
        }

        product.setStatus(
                ProductStatus.INACTIVE
        );
    }
    // =========================================================
    // PUBLIC CATALOGUE
    // =========================================================

    @Transactional(readOnly = true)
    public Page<ProductResponse> getActiveProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            Pageable pageable) {

        if (categoryId != null
                && !categoryRepository
                        .existsById(categoryId)) {

            throw new BadRequestException(
                    "Category not found"
            );
        }

        if (minPrice != null
                && minPrice.compareTo(
                        BigDecimal.ZERO
                ) < 0) {

            throw new BadRequestException(
                    "Minimum price cannot be negative"
            );
        }

        if (maxPrice != null
                && maxPrice.compareTo(
                        BigDecimal.ZERO
                ) < 0) {

            throw new BadRequestException(
                    "Maximum price cannot be negative"
            );
        }

        if (minPrice != null
                && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new BadRequestException(
                    "Minimum price cannot exceed maximum price"
            );
        }

        Specification<Product> specification =
                ProductSpecification.isActive()

                        .and(
                                ProductSpecification
                                        .matchesKeyword(
                                                keyword
                                        )
                        )

                        .and(
                                ProductSpecification
                                        .hasCategory(
                                                categoryId
                                        )
                        )

                        .and(
                                ProductSpecification
                                        .priceAtLeast(
                                                minPrice
                                        )
                        )

                        .and(
                                ProductSpecification
                                        .priceAtMost(
                                                maxPrice
                                        )
                        )

                        .and(
                                ProductSpecification
                                        .inStock(
                                                inStock
                                        )
                        )

                        .and(
                                ProductSpecification
                                        .orderByRelevance(
                                                keyword
                                        )
                        );

        return productRepository
                .findAll(
                        specification,
                        pageable
                )
                .map(productMapper::toResponse);
    }

    // =========================================================
    // PRODUCT DETAILS
    // =========================================================

    @Transactional
    public ProductResponse getProduct(
            Long productId) {

        Product product =
                productRepository
                        .findById(productId)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Product not found"
                                )
                        );

        if (product.getStatus()
                != ProductStatus.ACTIVE) {

            throw new BadRequestException(
                    "Product not found"
            );
        }

        recordProductView(product);

        return productMapper.toResponse(product);
    }

    // =========================================================
    // RECORD CUSTOMER PRODUCT VIEW
    // =========================================================

    private void recordProductView(
            Product product) {

        var authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(
                        authentication.getPrincipal()
                )) {

            return;
        }

        boolean isCustomer =
                authentication
                        .getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                authority
                                        .getAuthority()
                                        .equals(
                                                "ROLE_CUSTOMER"
                                        )
                        );

        if (!isCustomer) {
            return;
        }

        String email =
                authentication.getName();

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "User not found"
                                )
                        );

        ProductView productView =
                new ProductView();

        productView.setUser(user);
        productView.setProduct(product);

        productViewRepository.save(productView);
    }
}