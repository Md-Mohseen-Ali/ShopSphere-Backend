package com.shopsphere.ai.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "product_views",
    indexes = {
        @Index(
            name = "idx_product_views_user",
            columnList = "user_id"
        ),
        @Index(
            name = "idx_product_views_product",
            columnList = "product_id"
        ),
        @Index(
            name = "idx_product_views_viewed_at",
            columnList = "viewed_at"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class ProductView {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "product_view_seq"
    )
    @SequenceGenerator(
        name = "product_view_seq",
        sequenceName = "product_view_seq",
        allocationSize = 1
    )
    @Column(name = "view_id")
    private Long viewId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "user_id",
        nullable = false
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "product_id",
        nullable = false
    )
    private Product product;

    @Column(
        name = "viewed_at",
        nullable = false
    )
    private LocalDateTime viewedAt;

    @PrePersist
    protected void onCreate() {
        viewedAt = LocalDateTime.now();
    }
}