package com.shopsphere.ai.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere.ai.entity.Payment;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    List<Payment>
            findByOrder_OrderIdOrderByCreatedAtDesc(
                    Long orderId
            );

    boolean existsByOrder_OrderIdAndStatus(
            Long orderId,
            com.shopsphere.ai.enums.PaymentStatus status
    );
    
    Optional<Payment> findByPaymentIdAndOrder_User_UserId(
            Long paymentId,
            Long userId
    );
    Optional<Payment>
    findFirstByOrder_OrderIdOrderByCreatedAtDesc(
            Long orderId
    );
    
    List<Payment>
    findByOrder_User_UserIdOrderByCreatedAtDesc(
            Long userId
    );
}