package com.shopsphere.ai.dto.auth;
import com.shopsphere.ai.enums.AccountStatus;
import com.shopsphere.ai.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RegisterResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private Role role;
    private AccountStatus status;
}