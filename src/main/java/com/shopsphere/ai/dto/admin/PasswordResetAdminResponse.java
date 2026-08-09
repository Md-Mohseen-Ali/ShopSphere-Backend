package com.shopsphere.ai.dto.admin;

import java.time.LocalDateTime;

import com.shopsphere.ai.enums.PasswordResetStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PasswordResetAdminResponse {

    private Long resetId;

    private Long userId;
    private String fullName;
    private String email;
    private String phoneNumber;

    private PasswordResetStatus status;

    private LocalDateTime requestedAt;
    private LocalDateTime reviewedAt;

    private String reviewedBy;
    private String adminRemark;
}