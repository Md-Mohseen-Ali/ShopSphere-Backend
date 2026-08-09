package com.shopsphere.ai.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.address.CreateShippingAddressRequest;
import com.shopsphere.ai.dto.address.ShippingAddressResponse;
import com.shopsphere.ai.entity.ShippingAddress;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.ShippingAddressRepository;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShippingAddressService {

    private final ShippingAddressRepository shippingAddressRepository;
    private final UserRepository userRepository;

    @Transactional
    public ShippingAddressResponse create(
            CreateShippingAddressRequest request) {

        User user = getCurrentUser();

        ShippingAddress address = ShippingAddress.builder()
                .user(user)
                .fullName(request.getFullName().trim())
                .phoneNumber(request.getPhoneNumber().trim())
                .addressLine1(request.getAddressLine1().trim())
                .addressLine2(cleanOptional(request.getAddressLine2()))
                .city(request.getCity().trim())
                .state(request.getState().trim())
                .postalCode(request.getPostalCode().trim())
                .country(request.getCountry().trim())
                .build();

        ShippingAddress saved =
                shippingAddressRepository.save(address);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ShippingAddressResponse> getMyAddresses() {

        User user = getCurrentUser();

        return shippingAddressRepository
                .findByUser_UserIdOrderByAddressIdDesc(
                        user.getUserId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShippingAddress getOwnedAddress(
            Long addressId,
            User user) {

        return shippingAddressRepository
                .findByAddressIdAndUser_UserId(
                        addressId,
                        user.getUserId()
                )
                .orElseThrow(() ->
                        new BadRequestException(
                                "Shipping address not found"
                        )
                );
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

    private ShippingAddressResponse toResponse(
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

    private String cleanOptional(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}