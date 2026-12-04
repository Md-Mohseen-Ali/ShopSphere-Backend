package com.shopsphere.ai.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.ai.dto.admin.ReactivationAdminResponse;
import com.shopsphere.ai.dto.admin.ReactivationReviewRequest;
import com.shopsphere.ai.entity.AccountReactivationRequest;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.AccountStatus;
import com.shopsphere.ai.enums.ReactivationRequestStatus;
import com.shopsphere.ai.enums.Role;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.AccountReactivationRequestRepository;
import com.shopsphere.ai.repository.UserRepository;
import com.shopsphere.ai.mapper.ReactivationMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminReactivationService {

    private final AccountReactivationRequestRepository
            reactivationRequestRepository;

    private final UserRepository userRepository;
    private final ReactivationMapper reactivationMapper;
    @Transactional(readOnly = true)
    public Page<ReactivationAdminResponse> getPendingRequests(
            Pageable pageable) {

        return reactivationRequestRepository
                .findByStatus(
                        ReactivationRequestStatus.PENDING,
                        pageable
                )
                .map(reactivationMapper::toAdminResponse);
    }

    @Transactional
    public ReactivationAdminResponse approve(
            Long requestId,
            String adminEmail,
            ReactivationReviewRequest reviewRequest) {

        AccountReactivationRequest request =
                getPendingRequest(requestId);

        User admin = getAdmin(adminEmail);

        User customer = request.getUser();

        customer.setStatus(AccountStatus.ACTIVE);
        customer.invalidateSessions();

        request.setStatus(
                ReactivationRequestStatus.APPROVED
        );

        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(admin);
        request.setAdminRemark(
                cleanRemark(reviewRequest.getRemark())
        );

        return reactivationMapper.toAdminResponse(request);
    }

    @Transactional
    public ReactivationAdminResponse reject(
            Long requestId,
            String adminEmail,
            ReactivationReviewRequest reviewRequest) {

        AccountReactivationRequest request =
                getPendingRequest(requestId);

        User admin = getAdmin(adminEmail);

        request.setStatus(
                ReactivationRequestStatus.REJECTED
        );

        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(admin);
        request.setAdminRemark(
                cleanRemark(reviewRequest.getRemark())
        );

        return reactivationMapper.toAdminResponse(request);
    }

    private AccountReactivationRequest getPendingRequest(
            Long requestId) {

        AccountReactivationRequest request =
                reactivationRequestRepository
                    .findById(requestId)
                    .orElseThrow(() ->
                        new BadRequestException(
                                "Reactivation request not found"
                        )
                    );

        if (request.getStatus()
                != ReactivationRequestStatus.PENDING) {

            throw new BadRequestException(
                    "Reactivation request has already been reviewed"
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


}