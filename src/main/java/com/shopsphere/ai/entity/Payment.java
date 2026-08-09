package com.shopsphere.ai.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.shopsphere.ai.enums.PaymentMethod;
import com.shopsphere.ai.enums.PaymentStatus;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "PAYMENTS",
    indexes = {
        @Index(
            name = "IDX_PAYMENT_ORDER",
            columnList = "ORDER_ID"
        ),
        @Index(
            name = "IDX_PAYMENT_STATUS",
            columnList = "STATUS"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "payment_seq"
    )
    @SequenceGenerator(
        name = "payment_seq",
        sequenceName = "PAYMENT_SEQ",
        allocationSize = 1
    )
    @Column(name = "PAYMENT_ID")
    private Long paymentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "ORDER_ID",
        nullable = false
    )
    private Order order;

    @Column(
        name = "AMOUNT",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal amount;
    
    
    @Enumerated(EnumType.STRING)
    @Column(
        name = "PAYMENT_METHOD",
        length = 20
    )
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "STATUS",
        nullable = false,
        length = 20
    )
    private PaymentStatus status;

    @Column(
        name = "TRANSACTION_REFERENCE",
        nullable = false,
        unique = true,
        length = 100
    )
    private String transactionReference;

    @Column(
        name = "CREATED_AT",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (status == null) {
            status = PaymentStatus.PENDING;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}