package com.shopsphere.ai.mapper;

import org.springframework.stereotype.Component;

import com.shopsphere.ai.dto.admin.PasswordResetAdminResponse;
import com.shopsphere.ai.entity.PasswordResetRequest;
import com.shopsphere.ai.entity.User;

@Component
public class PasswordResetMapper {

    public PasswordResetAdminResponse toAdminResponse(
            PasswordResetRequest request) {

        User customer = request.getUser();

        return PasswordResetAdminResponse.builder()
                .resetId(request.getResetId())
                .userId(customer.getUserId())
                .fullName(customer.getFullName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .status(request.getStatus())
                .requestedAt(request.getRequestedAt())
                .reviewedAt(request.getReviewedAt())
                .reviewedBy(
                        request.getReviewedBy() == null
                                ? null
                                : request.getReviewedBy().getEmail()
                )
                .adminRemark(request.getAdminRemark())
                .build();
    }
}