package com.shopsphere.ai.dto.product;

import java.math.BigDecimal;

import com.shopsphere.ai.enums.ProductStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProductResponse {

    private Long productId;
    private String name;
    private String sku;
    private String description;

    private BigDecimal price;
    private Integer stockQuantity;

    private Long categoryId;
    private String categoryName;

    private String imageUrl;

    private ProductStatus status;
}