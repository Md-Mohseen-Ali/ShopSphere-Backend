package com.shopsphere.ai.service;

import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import com.shopsphere.ai.dto.payment.PaymentResponse;
import com.shopsphere.ai.entity.Order;
import com.shopsphere.ai.entity.Payment;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.PaymentMethod;
import com.shopsphere.ai.enums.PaymentStatus;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.OrderRepository;
import com.shopsphere.ai.repository.PaymentRepository;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Transactional
    public PaymentResponse processPayment(
            Long orderId,
            PaymentMethod paymentMethod) {

        User user = getCurrentUser();

        Order order = orderRepository
                .findByOrderIdAndUser_UserId(
                        orderId,
                        user.getUserId()
                )
                .orElseThrow(() ->
                        new BadRequestException(
                                "Order not found"
                        )
                );

        boolean alreadyPaid =
                paymentRepository
                        .existsByOrder_OrderIdAndStatus(
                                orderId,
                                PaymentStatus.SUCCESS
                        );

        if (alreadyPaid) {
            throw new BadRequestException(
                    "Order has already been paid"
            );
        }

        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotalAmount())
                .paymentMethod(paymentMethod)
                .status(PaymentStatus.PENDING)
                .transactionReference(
                        generateTransactionReference()
                )
                .build();

        Payment saved =
                paymentRepository.save(payment);

        return toResponse(saved);
    }

    private String generateTransactionReference() {

        return "TXN-" +
                UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .toUpperCase();
    }
    
    @Transactional(readOnly = true)
    public PaymentResponse getPayment(
            Long paymentId) {

        User user = getCurrentUser();

        Payment payment = paymentRepository
                .findByPaymentIdAndOrder_User_UserId(
                        paymentId,
                        user.getUserId()
                )
                .orElseThrow(() ->
                        new BadRequestException(
                                "Payment not found"
                        )
                );

        return toResponse(payment);
    }
    
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsForOrder(
            Long orderId) {

        User user = getCurrentUser();

        orderRepository
                .findByOrderIdAndUser_UserId(
                        orderId,
                        user.getUserId()
                )
                .orElseThrow(() ->
                        new BadRequestException(
                                "Order not found"
                        )
                );

        return paymentRepository
                .findByOrder_OrderIdOrderByCreatedAtDesc(
                        orderId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PaymentResponse toResponse(
            Payment payment) {

        return PaymentResponse.builder()
                .paymentId(payment.getPaymentId())
                .orderId(
                        payment.getOrder()
                                .getOrderId()
                )
                .amount(payment.getAmount())
                .paymentMethod(
                        payment.getPaymentMethod()
                )
                .status(payment.getStatus())
                .transactionReference(
                        payment.getTransactionReference()
                )
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
    
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPaymentHistory() {

        User user = getCurrentUser();

        return paymentRepository
                .findByOrder_User_UserIdOrderByCreatedAtDesc(
                        user.getUserId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private User getCurrentUser() {

        var authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(
                        authentication.getPrincipal())) {

            throw new BadRequestException(
                    "Authentication required"
            );
        }

        String email = authentication.getName();

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"
                        )
                );
    }
    @Transactional
    public PaymentResponse simulatePayment(
            Long paymentId,
            PaymentStatus outcome) {

        User user = getCurrentUser();

        Payment payment = paymentRepository
                .findById(paymentId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Payment not found"
                        )
                );

        if (!payment.getOrder()
                .getUser()
                .getUserId()
                .equals(user.getUserId())) {

            throw new BadRequestException(
                    "Payment not found"
            );
        }

        if (payment.getStatus()
                != PaymentStatus.PENDING) {

            throw new BadRequestException(
                    "Payment has already been processed"
            );
        }

        if (outcome != PaymentStatus.SUCCESS
                && outcome != PaymentStatus.FAILED) {

            throw new BadRequestException(
                    "Payment outcome must be SUCCESS or FAILED"
            );
        }

        payment.setStatus(outcome);

        Payment saved =
                paymentRepository.save(payment);

        return toResponse(saved);
    }
}