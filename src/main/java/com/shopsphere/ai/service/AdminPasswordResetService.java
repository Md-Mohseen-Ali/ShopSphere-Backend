package com.shopsphere.ai.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.admin.PasswordResetAdminResponse;
import com.shopsphere.ai.dto.admin.PasswordResetReviewRequest;
import com.shopsphere.ai.entity.PasswordResetRequest;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.PasswordResetStatus;
import com.shopsphere.ai.enums.Role;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.mapper.PasswordResetMapper;
import com.shopsphere.ai.repository.PasswordResetRequestRepository;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminPasswordResetService {

    private final PasswordResetRequestRepository
            passwordResetRequestRepository;

    private final UserRepository userRepository;

    private final PasswordResetMapper passwordResetMapper;

    @Transactional(readOnly = true)
    public Page<PasswordResetAdminResponse> getPendingRequests(
            Pageable pageable) {

        return passwordResetRequestRepository
                .findByStatus(
                        PasswordResetStatus.PENDING,
                        pageable
                )
                .map(passwordResetMapper::toAdminResponse);
    }

    @Transactional
    public PasswordResetAdminResponse reject(
            Long resetId,
            String adminEmail,
            PasswordResetReviewRequest reviewRequest) {

        PasswordResetRequest request =
                getPendingRequest(resetId);

        User admin = getAdmin(adminEmail);

        request.setStatus(PasswordResetStatus.REJECTED);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(admin);
        request.setAdminRemark(
                cleanRemark(reviewRequest.getRemark())
        );

        return passwordResetMapper.toAdminResponse(request);
    }

    private PasswordResetRequest getPendingRequest(Long resetId) {

        PasswordResetRequest request =
                passwordResetRequestRepository
                    .findById(resetId)
                    .orElseThrow(() ->
                        new BadRequestException(
                            "Password reset request not found"
                        )
                    );

        if (request.getStatus() != PasswordResetStatus.PENDING) {
            throw new BadRequestException(
                    "Password reset request has already been reviewed"
            );
        }

        return request;
    }

    private User getAdmin(String email) {

        User admin = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new BadRequestException("Admin not found")
                );

        if (admin.getRole() != Role.ADMIN) {
            throw new BadRequestException("Admin not found");
        }

        return admin;
    }

    private String cleanRemark(String remark) {

        if (remark == null || remark.isBlank()) {
            return null;
        }

        return remark.trim();
    }
    
    @Transactional
    public PasswordResetAdminResponse approve(
            Long resetId,
            String adminEmail,
            PasswordResetReviewRequest reviewRequest) {

        PasswordResetRequest request =
                getPendingRequest(resetId);

        User admin = getAdmin(adminEmail);

        request.setStatus(PasswordResetStatus.APPROVED);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(admin);
        request.setAdminRemark(
                cleanRemark(reviewRequest.getRemark())
        );

        return passwordResetMapper.toAdminResponse(request);
    }
}