package com.shopsphere.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.auth.PasswordResetRequestDto;
import com.shopsphere.ai.dto.auth.PasswordResetRequestResponse;
import com.shopsphere.ai.entity.PasswordResetRequest;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.PasswordResetStatus;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.PasswordResetRequestRepository;
import com.shopsphere.ai.repository.UserRepository;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import com.shopsphere.ai.dto.auth.ResetPasswordRequest;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetRequestRepository passwordResetRequestRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Transactional
    public PasswordResetRequestResponse createRequest(
            PasswordResetRequestDto request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase();

        String phoneNumber = request.getPhoneNumber().trim();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new BadRequestException(
                        "Unable to process password reset request"
                    )
                );

        if (!user.getPhoneNumber().equals(phoneNumber)) {
            throw new BadRequestException(
                    "Unable to process password reset request"
            );
        }

        boolean pendingExists =
                passwordResetRequestRepository
                    .existsByUserUserIdAndStatus(
                        user.getUserId(),
                        PasswordResetStatus.PENDING
                    );

        if (pendingExists) {
            throw new BadRequestException(
                    "A password reset request is already pending"
            );
        }

        PasswordResetRequest resetRequest =
                PasswordResetRequest.builder()
                    .user(user)
                    .status(PasswordResetStatus.PENDING)
                    .build();

        PasswordResetRequest saved =
                passwordResetRequestRepository.save(resetRequest);

        return PasswordResetRequestResponse.builder()
                .resetId(saved.getResetId())
                .status(saved.getStatus())
                .requestedAt(saved.getRequestedAt())
                .message(
                    "Password reset request submitted successfully"
                )
                .build();
    }
    
    @Transactional
    public void resetPassword(ResetPasswordRequest resetRequest) {

        PasswordResetRequest request =
                passwordResetRequestRepository
                    .findById(resetRequest.getResetId())
                    .orElseThrow(() ->
                        new BadRequestException(
                            "Unable to reset password"
                        )
                    );

        if (request.getStatus() != PasswordResetStatus.APPROVED) {
            throw new BadRequestException(
                    "Unable to reset password"
            );
        }

        User user = request.getUser();

        String email = resetRequest.getEmail()
                .trim()
                .toLowerCase();

        String phoneNumber =
                resetRequest.getPhoneNumber().trim();

        if (!user.getEmail().equalsIgnoreCase(email)
                || !user.getPhoneNumber().equals(phoneNumber)) {

            throw new BadRequestException(
                    "Unable to reset password"
            );
        }

        user.setPassword(
                passwordEncoder.encode(
                        resetRequest.getNewPassword()
                )
        );

        // Invalidate every JWT issued before this password reset.
        int currentSessionVersion = user.getSessionVersion() == null
                ? 0
                : user.getSessionVersion();
        user.setSessionVersion(currentSessionVersion + 1);

        request.setStatus(PasswordResetStatus.USED);
        request.setUsedAt(LocalDateTime.now());
    }
}