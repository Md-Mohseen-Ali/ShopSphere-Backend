package com.shopsphere.ai.dto.checkout;

import java.math.BigDecimal;
import java.util.List;

import com.shopsphere.ai.dto.address.ShippingAddressResponse;
import com.shopsphere.ai.dto.cart.CartItemResponse;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CheckoutSummaryResponse {

    private List<CartItemResponse> items;

    private int totalItems;

    private BigDecimal subtotal;

    private ShippingAddressResponse shippingAddress;
}