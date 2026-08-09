package com.shopsphere.ai.dto.admin;

import java.time.LocalDateTime;

import com.shopsphere.ai.enums.AccountStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CustomerResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private AccountStatus status;
    private LocalDateTime createdAt;
}