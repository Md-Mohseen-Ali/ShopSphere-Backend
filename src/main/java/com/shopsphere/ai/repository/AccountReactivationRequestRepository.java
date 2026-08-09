package com.shopsphere.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.shopsphere.ai.entity.AccountReactivationRequest;
import com.shopsphere.ai.enums.ReactivationRequestStatus;

public interface AccountReactivationRequestRepository
        extends JpaRepository<AccountReactivationRequest, Long> {

    boolean existsByUserUserIdAndStatus(
            Long userId,
            ReactivationRequestStatus status
    );
    
    Page<AccountReactivationRequest> findByStatus(
            ReactivationRequestStatus status,
            Pageable pageable
    );
}