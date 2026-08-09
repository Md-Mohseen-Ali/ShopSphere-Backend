package com.shopsphere.ai.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.ai.dto.admin.CreateCategoryRequest;
import com.shopsphere.ai.dto.admin.CreateProductRequest;
import com.shopsphere.ai.dto.product.CategoryResponse;
import com.shopsphere.ai.dto.product.ProductResponse;
import com.shopsphere.ai.service.CategoryService;
import com.shopsphere.ai.service.ProductService;
import com.shopsphere.ai.dto.admin.UpdateProductRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/catalog")
@RequiredArgsConstructor
public class AdminCatalogController {

    private final CategoryService categoryService;
    private final ProductService productService;

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(categoryService.create(request));
    }

    @PostMapping("/products")
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(productService.create(request));
    }
    
    @PutMapping("/products/{productId}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductRequest request) {

        return ResponseEntity.ok(
                productService.update(productId, request)
        );
    }
    
    @DeleteMapping("/products/{productId}")
    public ResponseEntity<Void> deactivateProduct(
            @PathVariable Long productId) {

        productService.deactivate(productId);

        return ResponseEntity
                .noContent()
                .build();
    }
}