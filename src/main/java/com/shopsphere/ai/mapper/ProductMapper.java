package com.shopsphere.ai.mapper;

import org.springframework.stereotype.Component;

import com.shopsphere.ai.dto.product.ProductResponse;
import com.shopsphere.ai.entity.Product;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {

        return ProductResponse.builder()
                .productId(product.getProductId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .categoryId(product.getCategory().getCategoryId())
                .categoryName(product.getCategory().getName())
                .imageUrl(product.getImageUrl())
                .status(product.getStatus())
                .build();
    }
}