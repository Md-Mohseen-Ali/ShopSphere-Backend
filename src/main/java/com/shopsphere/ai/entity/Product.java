package com.shopsphere.ai.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.shopsphere.ai.enums.ProductStatus;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "PRODUCTS",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_PRODUCT_SKU",
            columnNames = "SKU"
        )
    },
    indexes = {
        @Index(
            name = "IDX_PRODUCT_CATEGORY",
            columnList = "CATEGORY_ID"
        ),
        @Index(
            name = "IDX_PRODUCT_STATUS",
            columnList = "STATUS"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "product_seq"
    )
    @SequenceGenerator(
        name = "product_seq",
        sequenceName = "PRODUCT_SEQ",
        allocationSize = 1
    )
    @Column(name = "PRODUCT_ID")
    private Long productId;

    @Column(
        name = "NAME",
        nullable = false,
        length = 200
    )
    private String name;

    @Column(
        name = "SKU",
        nullable = false,
        length = 50
    )
    private String sku;

    @Column(name = "DESCRIPTION", length = 2000)
    private String description;

    @Column(
        name = "PRICE",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal price;

    @Column(
        name = "STOCK_QUANTITY",
        nullable = false
    )
    private Integer stockQuantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "CATEGORY_ID",
        nullable = false
    )
    private Category category;

    @Column(
        name = "IMAGE_URL",
        length = 1000
    )
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "STATUS",
        nullable = false,
        length = 20
    )
    private ProductStatus status;

    @Version
    @Column(name = "VERSION", nullable = false)
    private Long version;

    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (status == null) {
            status = ProductStatus.ACTIVE;
        }

        if (stockQuantity == null) {
            stockQuantity = 0;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}