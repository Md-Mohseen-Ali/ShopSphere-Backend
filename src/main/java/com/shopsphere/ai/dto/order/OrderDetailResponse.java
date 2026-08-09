package com.shopsphere.ai.dto.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.shopsphere.ai.enums.OrderStatus;
import com.shopsphere.ai.enums.PaymentStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrderDetailResponse {

    private Long orderId;
    private OrderStatus status;

    private List<OrderItemResponse> items;

    private int totalItems;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;

    private String shippingFullName;
    private String shippingPhoneNumber;
    private String shippingAddressLine1;
    private String shippingAddressLine2;
    private String shippingCity;
    private String shippingState;
    private String shippingPostalCode;
    private String shippingCountry;

    private PaymentStatus paymentStatus;
}