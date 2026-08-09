package com.shopsphere.ai.mapper;

import org.springframework.stereotype.Component; 

import com.shopsphere.ai.dto.admin.ReactivationAdminResponse;
import com.shopsphere.ai.entity.AccountReactivationRequest;
import com.shopsphere.ai.entity.User;

@Component
public class ReactivationMapper {

    public ReactivationAdminResponse toAdminResponse(
            AccountReactivationRequest request) {

        User customer = request.getUser();

        return ReactivationAdminResponse.builder()
                .requestId(request.getRequestId())
                .userId(customer.getUserId())
                .fullName(customer.getFullName())
                .email(customer.getEmail())
                .accountStatus(customer.getStatus())
                .reason(request.getReason())
                .requestStatus(request.getStatus())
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