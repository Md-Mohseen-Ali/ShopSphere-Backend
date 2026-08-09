package com.shopsphere.ai.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shopsphere.ai.entity.ProductView;
import com.shopsphere.ai.enums.ProductStatus;

public interface ProductViewRepository
        extends JpaRepository<ProductView, Long> {

    List<ProductView>
            findTop20ByUser_UserIdOrderByViewedAtDesc(
                    Long userId
            );

    @Query("""
           SELECT pv.product.productId, COUNT(pv)
           FROM ProductView pv
           WHERE pv.product.status = :status
           GROUP BY pv.product.productId
           ORDER BY COUNT(pv) DESC
           """)
    List<Object[]> findPopularProductIds(
            @Param("status") ProductStatus status,
            Pageable pageable
    );
}