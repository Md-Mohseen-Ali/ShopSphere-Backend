package com.shopsphere.ai.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.shopsphere.ai.enums.PaymentMethod;
import com.shopsphere.ai.enums.PaymentStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PaymentResponse {

    private Long paymentId;

    private Long orderId;

    private BigDecimal amount;

    private PaymentMethod paymentMethod;
    
    private PaymentStatus status;

    private String transactionReference;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}