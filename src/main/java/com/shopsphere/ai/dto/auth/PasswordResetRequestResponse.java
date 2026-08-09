package com.shopsphere.ai.dto.auth;

import java.time.LocalDateTime;

import com.shopsphere.ai.enums.PasswordResetStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PasswordResetRequestResponse {

    private Long resetId;
    private PasswordResetStatus status;
    private LocalDateTime requestedAt;
    private String message;
}