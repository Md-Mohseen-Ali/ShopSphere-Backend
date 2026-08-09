package com.shopsphere.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.shopsphere.ai.entity.PasswordResetRequest;
import com.shopsphere.ai.enums.PasswordResetStatus;

public interface PasswordResetRequestRepository
        extends JpaRepository<PasswordResetRequest, Long> {

    boolean existsByUserUserIdAndStatus(
            Long userId,
            PasswordResetStatus status
    );
    
    Page<PasswordResetRequest> findByStatus(
            PasswordResetStatus status,
            Pageable pageable
    );
}