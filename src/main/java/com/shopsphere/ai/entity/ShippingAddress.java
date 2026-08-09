package com.shopsphere.ai.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "SHIPPING_ADDRESSES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingAddress {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "shipping_address_seq"
    )
    @SequenceGenerator(
        name = "shipping_address_seq",
        sequenceName = "SHIPPING_ADDRESS_SEQ",
        allocationSize = 1
    )
    @Column(name = "ADDRESS_ID")
    private Long addressId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @Column(name = "FULL_NAME", nullable = false, length = 100)
    private String fullName;

    @Column(name = "PHONE_NUMBER", nullable = false, length = 15)
    private String phoneNumber;

    @Column(name = "ADDRESS_LINE1", nullable = false, length = 255)
    private String addressLine1;

    @Column(name = "ADDRESS_LINE2", length = 255)
    private String addressLine2;

    @Column(name = "CITY", nullable = false, length = 100)
    private String city;

    @Column(name = "STATE", nullable = false, length = 100)
    private String state;

    @Column(name = "POSTAL_CODE", nullable = false, length = 10)
    private String postalCode;

    @Column(name = "COUNTRY", nullable = false, length = 100)
    private String country;

    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}