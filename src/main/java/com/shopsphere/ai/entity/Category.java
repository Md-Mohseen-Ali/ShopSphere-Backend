package com.shopsphere.ai.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "CATEGORIES",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_CATEGORY_NAME",
            columnNames = "NAME"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "category_seq"
    )
    @SequenceGenerator(
        name = "category_seq",
        sequenceName = "CATEGORY_SEQ",
        allocationSize = 1
    )
    @Column(name = "CATEGORY_ID")
    private Long categoryId;

    @Column(
        name = "NAME",
        nullable = false,
        length = 100
    )
    private String name;

    @Column(name = "DESCRIPTION", length = 500)
    private String description;

    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}