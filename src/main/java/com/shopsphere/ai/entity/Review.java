package com.shopsphere.ai.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "REVIEWS",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_REVIEW_USER_PRODUCT",
            columnNames = {
                "USER_ID",
                "PRODUCT_ID"
            }
        )
    },
    indexes = {
        @Index(
            name = "IDX_REVIEW_PRODUCT",
            columnList = "PRODUCT_ID"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "review_seq"
    )
    @SequenceGenerator(
        name = "review_seq",
        sequenceName = "REVIEW_SEQ",
        allocationSize = 1
    )
    @Column(name = "REVIEW_ID")
    private Long reviewId;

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
        name = "RATING",
        nullable = false
    )
    private Integer rating;

    @Column(
    	    name = "REVIEW_COMMENT",
    	    length = 2000
    	)
    	private String comment;

    @Column(
        name = "CREATED_AT",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(
        name = "UPDATED_AT",
        nullable = false
    )
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {

        LocalDateTime now =
                LocalDateTime.now();

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {

        updatedAt =
                LocalDateTime.now();
    }
}