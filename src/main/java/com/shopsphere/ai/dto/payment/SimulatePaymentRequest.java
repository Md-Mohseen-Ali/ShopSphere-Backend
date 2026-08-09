package com.shopsphere.ai.dto.payment;

import com.shopsphere.ai.enums.PaymentStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SimulatePaymentRequest {

    @NotNull(message = "Payment outcome is required")
    private PaymentStatus outcome;
}