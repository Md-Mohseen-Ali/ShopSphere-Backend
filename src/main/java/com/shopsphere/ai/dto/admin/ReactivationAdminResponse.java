package com.shopsphere.ai.dto.admin;

import java.time.LocalDateTime;

import com.shopsphere.ai.enums.AccountStatus;
import com.shopsphere.ai.enums.ReactivationRequestStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReactivationAdminResponse {

    private Long requestId;

    private Long userId;
    private String fullName;
    private String email;

    private AccountStatus accountStatus;

    private String reason;
    private ReactivationRequestStatus requestStatus;

    private LocalDateTime requestedAt;
    private LocalDateTime reviewedAt;

    private String reviewedBy;
    private String adminRemark;
}