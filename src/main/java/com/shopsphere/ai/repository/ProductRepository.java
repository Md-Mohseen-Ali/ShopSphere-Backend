package com.shopsphere.ai.repository;

import org.springframework.data.domain.Page; 
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.shopsphere.ai.entity.Product;
import com.shopsphere.ai.enums.ProductStatus;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository
extends JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {

    boolean existsBySkuIgnoreCase(String sku);

    Page<Product> findByStatus(
            ProductStatus status,
            Pageable pageable
    );
    
    Page<Product> findByStatusAndCategory_CategoryId(
            ProductStatus status,
            Long categoryId,
            Pageable pageable
    );
    
    List<Product> findTop10ByCategory_CategoryIdAndStatusAndProductIdNotIn(
            Long categoryId,
            ProductStatus status,
            List<Long> productIds
    );    
    
}