package com.shopsphere.ai.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.auth.ReactivationRequest;
import com.shopsphere.ai.dto.auth.ReactivationResponse;
import com.shopsphere.ai.entity.AccountReactivationRequest;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.AccountStatus;
import com.shopsphere.ai.enums.ReactivationRequestStatus;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.exception.InvalidCredentialsException;
import com.shopsphere.ai.repository.AccountReactivationRequestRepository;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountReactivationService {

    private final UserRepository userRepository;
    private final AccountReactivationRequestRepository
            reactivationRequestRepository;

    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ReactivationResponse requestReactivation(
            ReactivationRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new InvalidCredentialsException(
                            "Invalid email or password"
                    )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        if (user.getStatus() == AccountStatus.ACTIVE) {
            throw new BadRequestException(
                    "Account is already active"
            );
        }

        boolean pendingRequestExists =
                reactivationRequestRepository
                    .existsByUserUserIdAndStatus(
                        user.getUserId(),
                        ReactivationRequestStatus.PENDING
                    );

        if (pendingRequestExists) {
            throw new BadRequestException(
                    "A reactivation request is already pending"
            );
        }

        AccountReactivationRequest reactivationRequest =
                AccountReactivationRequest.builder()
                    .user(user)
                    .reason(request.getReason().trim())
                    .status(ReactivationRequestStatus.PENDING)
                    .build();

        AccountReactivationRequest saved =
                reactivationRequestRepository.save(
                        reactivationRequest
                );

        return ReactivationResponse.builder()
                .requestId(saved.getRequestId())
                .email(user.getEmail())
                .status(saved.getStatus())
                .requestedAt(saved.getRequestedAt())
                .message(
                    "Reactivation request submitted successfully"
                )
                .build();
    }
}