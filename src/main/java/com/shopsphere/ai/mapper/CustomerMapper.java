package com.shopsphere.ai.mapper;

import org.springframework.stereotype.Component;

import com.shopsphere.ai.dto.admin.CustomerResponse;
import com.shopsphere.ai.entity.User;

@Component
public class CustomerMapper {

    public CustomerResponse toResponse(User user) {

        return CustomerResponse.builder()
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }
}