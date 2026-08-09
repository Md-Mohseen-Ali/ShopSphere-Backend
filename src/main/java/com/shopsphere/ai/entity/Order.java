package com.shopsphere.ai.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.shopsphere.ai.enums.OrderStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "order_seq"
    )
    @SequenceGenerator(
            name = "order_seq",
            sequenceName = "order_seq",
            allocationSize = 1
    )
    @Column(name = "order_id")
    private Long orderId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 30
    )
    private OrderStatus status;

    @Column(
            name = "total_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal totalAmount;

    /*
     * Shipping-address snapshot.
     *
     * These values belong to the order itself so historical
     * orders do not change if the customer's saved address
     * changes later.
     *
     * Nullable for now because existing test orders were
     * created before shipping addresses were introduced.
     */

    @Column(
            name = "shipping_full_name",
            length = 100
    )
    private String shippingFullName;

    @Column(
            name = "shipping_phone_number",
            length = 15
    )
    private String shippingPhoneNumber;

    @Column(
            name = "shipping_address_line1",
            length = 255
    )
    private String shippingAddressLine1;

    @Column(
            name = "shipping_address_line2",
            length = 255
    )
    private String shippingAddressLine2;

    @Column(
            name = "shipping_city",
            length = 100
    )
    private String shippingCity;

    @Column(
            name = "shipping_state",
            length = 100
    )
    private String shippingState;

    @Column(
            name = "shipping_postal_code",
            length = 10
    )
    private String shippingPostalCode;

    @Column(
            name = "shipping_country",
            length = 100
    )
    private String shippingCountry;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderItem> items =
            new ArrayList<>();

    @PrePersist
    protected void onCreate() {

        createdAt = LocalDateTime.now();

        if (status == null) {
            status = OrderStatus.PLACED;
        }
    }
}