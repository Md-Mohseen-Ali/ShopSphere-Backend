package com.shopsphere.ai.dto.auth;

import java.time.LocalDateTime;

import com.shopsphere.ai.enums.ReactivationRequestStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReactivationResponse {

    private Long requestId;
    private String email;
    private ReactivationRequestStatus status;
    private LocalDateTime requestedAt;
    private String message;
}