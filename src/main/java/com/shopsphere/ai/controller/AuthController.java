package com.shopsphere.ai.controller;
import com.shopsphere.ai.dto.auth.ReactivationRequest; 
import com.shopsphere.ai.dto.auth.ReactivationResponse;
import com.shopsphere.ai.dto.auth.PasswordResetRequestResponse; 
import com.shopsphere.ai.service.AccountReactivationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.shopsphere.ai.dto.auth.LoginRequest;
import com.shopsphere.ai.dto.auth.LoginResponse;
import com.shopsphere.ai.dto.auth.RegisterRequest;
import com.shopsphere.ai.dto.auth.RegisterResponse;
import com.shopsphere.ai.dto.auth.PasswordResetRequestDto;
import com.shopsphere.ai.service.AuthService;
import com.shopsphere.ai.service.PasswordResetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.shopsphere.ai.dto.auth.ResetPasswordRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import com.shopsphere.ai.service.TokenRevocationService;




@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AccountReactivationService accountReactivationService;
    private final PasswordResetService passwordResetService;
    private final TokenRevocationService tokenRevocationService;
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/reactivation-request")
    public ResponseEntity<ReactivationResponse> requestReactivation(
            @Valid @RequestBody ReactivationRequest request) {

        return ResponseEntity.ok(
                accountReactivationService.requestReactivation(request)
        );
    }
    
    @PostMapping("/password-reset-request")
    public ResponseEntity<PasswordResetRequestResponse>
            requestPasswordReset(
                @Valid @RequestBody PasswordResetRequestDto request) {

        return ResponseEntity.ok(
                passwordResetService.createRequest(request)
        );
    }
    @PatchMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(request);

        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request) {

        String authHeader =
                request.getHeader("Authorization");

        if (authHeader != null
                && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            tokenRevocationService.revoke(token);
        }

        SecurityContextHolder.clearContext();

        return ResponseEntity.noContent().build();
    }
}