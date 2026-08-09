package com.shopsphere.ai.dto.admin;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordResetReviewRequest {

    @Size(
        max = 500,
        message = "Admin remark cannot exceed 500 characters"
    )
    private String remark;
}