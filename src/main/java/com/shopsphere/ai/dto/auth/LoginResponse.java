package com.shopsphere.ai.dto.auth;

import com.shopsphere.ai.enums.Role;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {

    private String accessToken;
    private String tokenType;
    private long expiresIn;

    private Long userId;
    private String fullName;
    private String email;
    private Role role;
}