package com.shopsphere.ai.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.customer.AccountResponse;
import com.shopsphere.ai.dto.customer.DeactivateAccountRequest;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.AccountStatus;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.exception.InvalidCredentialsException;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerAccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AccountResponse deactivateAccount(
            String email,
            DeactivateAccountRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new BadRequestException("User not found")
                );

        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException(
                    "Only an active account can be deactivated"
            );
        }

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException(
                    "Invalid password"
            );
        }

        user.setStatus(AccountStatus.DEACTIVATED);

        return AccountResponse.builder()
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .status(user.getStatus())
                .message("Account deactivated successfully")
                .build();
    }
}