package com.shopsphere.ai.dto.customer;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeactivateAccountRequest {

    @NotBlank(message = "Password is required")
    private String password;
}