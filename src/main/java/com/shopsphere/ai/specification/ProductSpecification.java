package com.shopsphere.ai.specification;

import java.math.BigDecimal;

import org.springframework.data.jpa.domain.Specification;

import com.shopsphere.ai.entity.Product;
import com.shopsphere.ai.enums.ProductStatus;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<Product> isActive() {

        return (root, query, cb) ->
                cb.equal(
                        root.get("status"),
                        ProductStatus.ACTIVE
                );
    }

    public static Specification<Product> hasCategory(
            Long categoryId) {

        return (root, query, cb) -> {

            if (categoryId == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("category").get("categoryId"),
                    categoryId
            );
        };
    }

    public static Specification<Product> priceAtLeast(
            BigDecimal minPrice) {

        return (root, query, cb) -> {

            if (minPrice == null) {
                return cb.conjunction();
            }

            return cb.greaterThanOrEqualTo(
                    root.get("price"),
                    minPrice
            );
        };
    }

    public static Specification<Product> priceAtMost(
            BigDecimal maxPrice) {

        return (root, query, cb) -> {

            if (maxPrice == null) {
                return cb.conjunction();
            }

            return cb.lessThanOrEqualTo(
                    root.get("price"),
                    maxPrice
            );
        };
    }

    public static Specification<Product> inStock(
            Boolean inStock) {

        return (root, query, cb) -> {

            if (inStock == null) {
                return cb.conjunction();
            }

            if (inStock) {
                return cb.greaterThan(
                        root.get("stockQuantity"),
                        0
                );
            }

            return cb.equal(
                    root.get("stockQuantity"),
                    0
            );
        };
    }

    public static Specification<Product> matchesKeyword(
            String keyword) {

        return (root, query, cb) -> {

            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String pattern =
                    "%" + keyword.trim().toLowerCase() + "%";

            return cb.or(
                    cb.like(
                            cb.lower(root.get("name")),
                            pattern
                    ),
                    cb.like(
                            cb.lower(
                                    cb.coalesce(
                                            root.get("description"),
                                            ""
                                    )
                            ),
                            pattern
                    ),
                    cb.like(
                            cb.lower(
                                    root.get("category").get("name")
                            ),
                            pattern
                    ),
                    cb.like(
                            cb.lower(root.get("sku")),
                            pattern
                    )
            );
        };
    }

    public static Specification<Product> orderByRelevance(
            String keyword) {

        return (root, query, cb) -> {

            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String value = keyword.trim().toLowerCase();
            String contains = "%" + value + "%";
            String startsWith = value + "%";

            var relevance = cb.<Integer>selectCase()

                    // 1 — Exact product name
                    .when(
                            cb.equal(
                                    cb.lower(root.get("name")),
                                    value
                            ),
                            1
                    )

                    // 2 — Product name begins with keyword
                    .when(
                            cb.like(
                                    cb.lower(root.get("name")),
                                    startsWith
                            ),
                            2
                    )

                    // 3 — Product name contains keyword
                    .when(
                            cb.like(
                                    cb.lower(root.get("name")),
                                    contains
                            ),
                            3
                    )

                    // 4 — Category contains keyword
                    .when(
                            cb.like(
                                    cb.lower(
                                            root.get("category").get("name")
                                    ),
                                    contains
                            ),
                            4
                    )

                    // 5 — SKU contains keyword
                    .when(
                            cb.like(
                                    cb.lower(root.get("sku")),
                                    contains
                            ),
                            5
                    )

                    // 6 — Description contains keyword
                    .when(
                            cb.like(
                                    cb.lower(
                                            cb.coalesce(
                                                    root.get("description"),
                                                    ""
                                            )
                                    ),
                                    contains
                            ),
                            6
                    )

                    .otherwise(7);

            query.orderBy(
                    cb.asc(relevance),
                    cb.asc(root.get("productId"))
            );

            return cb.conjunction();
        };
    }
}