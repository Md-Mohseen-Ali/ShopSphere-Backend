package com.shopsphere.ai.controller;

import java.util.List;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.product.CategoryResponse;
import com.shopsphere.ai.dto.product.ProductResponse;
import com.shopsphere.ai.service.CategoryService;
import com.shopsphere.ai.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/products")
    public Page<ProductResponse> getProducts(

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            Long categoryId,

            @RequestParam(required = false)
            BigDecimal minPrice,

            @RequestParam(required = false)
            BigDecimal maxPrice,

            @RequestParam(required = false)
            Boolean inStock,

            @PageableDefault(size = 20)
            Pageable pageable) {

        return productService.getActiveProducts(
                keyword,
                categoryId,
                minPrice,
                maxPrice,
                inStock,
                pageable
        );
    }

    @GetMapping("/categories")
    public List<CategoryResponse> getCategories() {

        return categoryService.getAll();
    }
    
    @GetMapping("/products/{productId}")
    public ProductResponse getProduct(
            @PathVariable Long productId) {

        return productService.getProduct(productId);
    }
}