package com.shopsphere.ai.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "WISHLIST_ITEMS",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_WISHLIST_USER_PRODUCT",
            columnNames = {
                "USER_ID",
                "PRODUCT_ID"
            }
        )
    },
    indexes = {
        @Index(
            name = "IDX_WISHLIST_USER",
            columnList = "USER_ID"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistItem {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "wishlist_item_seq"
    )
    @SequenceGenerator(
        name = "wishlist_item_seq",
        sequenceName = "WISHLIST_ITEM_SEQ",
        allocationSize = 1
    )
    @Column(name = "WISHLIST_ITEM_ID")
    private Long wishlistItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "USER_ID",
        nullable = false
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "PRODUCT_ID",
        nullable = false
    )
    private Product product;

    @Column(
        name = "CREATED_AT",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}