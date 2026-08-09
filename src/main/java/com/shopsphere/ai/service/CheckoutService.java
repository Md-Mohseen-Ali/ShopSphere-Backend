package com.shopsphere.ai.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.address.ShippingAddressResponse;
import com.shopsphere.ai.dto.cart.CartItemResponse;
import com.shopsphere.ai.dto.checkout.CheckoutSummaryResponse;
import com.shopsphere.ai.entity.Cart;
import com.shopsphere.ai.entity.Product;
import com.shopsphere.ai.entity.ShippingAddress;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.CartRepository;
import com.shopsphere.ai.repository.ShippingAddressRepository;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final CartRepository cartRepository;
    private final ShippingAddressRepository shippingAddressRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public CheckoutSummaryResponse getSummary(
            Long addressId) {

        User user = getCurrentUser();

        ShippingAddress address =
                shippingAddressRepository
                        .findByAddressIdAndUser_UserId(
                                addressId,
                                user.getUserId()
                        )
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Shipping address not found"
                                )
                        );

        Cart cart = cartRepository
                .findByUser_UserId(user.getUserId())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Cart is empty"
                        )
                );

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException(
                    "Cart is empty"
            );
        }

        List<CartItemResponse> items =
                cart.getItems()
                        .stream()
                        .map(item -> {

                            Product product =
                                    item.getProduct();

                            BigDecimal subtotal =
                                    product.getPrice()
                                            .multiply(
                                                BigDecimal.valueOf(
                                                    item.getQuantity()
                                                )
                                            );

                            return CartItemResponse.builder()
                                    .cartItemId(
                                            item.getCartItemId()
                                    )
                                    .productId(
                                            product.getProductId()
                                    )
                                    .productName(
                                            product.getName()
                                    )
                                    .imageUrl(
                                            product.getImageUrl()
                                    )
                                    .unitPrice(
                                            product.getPrice()
                                    )
                                    .quantity(
                                            item.getQuantity()
                                    )
                                    .subtotal(subtotal)
                                    .availableStock(
                                            product.getStockQuantity()
                                    )
                                    .build();
                        })
                        .toList();

        int totalItems =
                items.stream()
                        .mapToInt(
                            CartItemResponse::getQuantity
                        )
                        .sum();

        BigDecimal subtotal =
                items.stream()
                        .map(
                            CartItemResponse::getSubtotal
                        )
                        .reduce(
                            BigDecimal.ZERO,
                            BigDecimal::add
                        );

        return CheckoutSummaryResponse.builder()
                .items(items)
                .totalItems(totalItems)
                .subtotal(subtotal)
                .shippingAddress(
                        toAddressResponse(address)
                )
                .build();
    }

    private ShippingAddressResponse toAddressResponse(
            ShippingAddress address) {

        return ShippingAddressResponse.builder()
                .addressId(address.getAddressId())
                .fullName(address.getFullName())
                .phoneNumber(address.getPhoneNumber())
                .addressLine1(address.getAddressLine1())
                .addressLine2(address.getAddressLine2())
                .city(address.getCity())
                .state(address.getState())
                .postalCode(address.getPostalCode())
                .country(address.getCountry())
                .build();
    }

    private User getCurrentUser() {

        var authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(
                        authentication.getPrincipal())) {

            throw new BadRequestException(
                    "Authentication required"
            );
        }

        String email = authentication.getName();

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"
                        )
                );
    }
}