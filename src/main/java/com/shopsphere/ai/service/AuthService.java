package com.shopsphere.ai.service;

import org.springframework.security.crypto.password.PasswordEncoder; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.ai.exception.ResourceAlreadyExistsException;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.dto.auth.RegisterRequest;
import com.shopsphere.ai.dto.auth.RegisterResponse;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.AccountStatus;
import com.shopsphere.ai.enums.Role;
import com.shopsphere.ai.repository.UserRepository;
import com.shopsphere.ai.dto.auth.LoginRequest;
import com.shopsphere.ai.dto.auth.LoginResponse;
import com.shopsphere.ai.exception.AccountBlockedException;
import com.shopsphere.ai.exception.AccountDeactivatedException;
import com.shopsphere.ai.exception.InvalidCredentialsException;
import com.shopsphere.ai.security.JwtService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();
        String phoneNumber = request.getPhoneNumber().trim();

        if (userRepository.existsByEmail(email)) {
        	throw new ResourceAlreadyExistsException("Email is already registered");
        }

        if (userRepository.existsByPhoneNumber(phoneNumber)) {
        	throw new ResourceAlreadyExistsException("Phone number is already registered");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
        	throw new BadRequestException("Password and confirm password do not match");
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(email)
                .phoneNumber(phoneNumber)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .status(AccountStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);

        return RegisterResponse.builder()
                .userId(savedUser.getUserId())
                .fullName(savedUser.getFullName())
                .email(savedUser.getEmail())
                .phoneNumber(savedUser.getPhoneNumber())
                .role(savedUser.getRole())
                .status(savedUser.getStatus())
                .build();
    }
    
    //Login
    
    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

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

        if (user.getStatus() == AccountStatus.BLOCKED) {
            throw new AccountBlockedException(
                    "Your account has been blocked"
            );
        }
        if (user.getStatus() == AccountStatus.DEACTIVATED) {
            throw new AccountDeactivatedException(
                    "Your account is deactivated"
            );
        }

        String token = jwtService.generateToken(user);

        return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationSeconds())
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}