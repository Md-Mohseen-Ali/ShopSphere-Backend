package com.shopsphere.ai.mapper;

import org.springframework.stereotype.Component;

import com.shopsphere.ai.dto.product.CategoryResponse;
import com.shopsphere.ai.entity.Category;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {

        return CategoryResponse.builder()
                .categoryId(category.getCategoryId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}