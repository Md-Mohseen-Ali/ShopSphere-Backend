package com.shopsphere.ai.dto.customer;

import com.shopsphere.ai.enums.AccountStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AccountResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private AccountStatus status;
    private String message;
}