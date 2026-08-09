package com.shopsphere.ai.dto.product;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CategoryResponse {

    private Long categoryId;
    private String name;
    private String description;
}