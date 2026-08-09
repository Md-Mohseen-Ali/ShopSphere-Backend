package com.shopsphere.ai.bootstrap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.AccountStatus;
import com.shopsphere.ai.enums.Role;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name}")
    private String adminName;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.phone}")
    private String adminPhone;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {

        String email = adminEmail.trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            return;
        }

        User admin = User.builder()
                .fullName(adminName.trim())
                .email(email)
                .phoneNumber(adminPhone.trim())
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .status(AccountStatus.ACTIVE)
                .build();

        userRepository.save(admin);

        System.out.println("Initial ShopSphere admin created.");
    }
}