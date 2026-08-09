package com.shopsphere.ai.service.image;

public interface ProductImageService {

    String findImageUrl(
            String productName,
            String categoryName
    );
}