package com.shopsphere.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.admin.CreateCategoryRequest;
import com.shopsphere.ai.dto.product.CategoryResponse;
import com.shopsphere.ai.entity.Category;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.mapper.CategoryMapper;
import com.shopsphere.ai.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;
import java.util.List;
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryResponse create(CreateCategoryRequest request) {

        String name = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException(
                    "Category already exists"
            );
        }

        String description =
                request.getDescription() == null
                        || request.getDescription().isBlank()
                        ? null
                        : request.getDescription().trim();

        Category category = Category.builder()
                .name(name)
                .description(description)
                .build();

        Category saved = categoryRepository.save(category);

        return categoryMapper.toResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {

        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }
}