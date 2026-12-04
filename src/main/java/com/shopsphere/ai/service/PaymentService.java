package com.shopsphere.ai.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.payment.PaymentResponse;
import com.shopsphere.ai.entity.Order;
import com.shopsphere.ai.entity.Payment;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.OrderStatus;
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

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public PaymentResponse processPayment(Long orderId, PaymentMethod paymentMethod) {
        User user = getCurrentUser();

        // Serialize payment creation and cancellation/confirmation for this order.
        Order order = orderRepository.findOwnedOrderForUpdate(orderId, user.getUserId())
            .orElseThrow(() -> new BadRequestException("Order not found"));

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BadRequestException(
                "Payment can only be initiated for an order that is still placed"
            );
        }

        List<Payment> existingAttempts =
            paymentRepository.findByOrder_OrderIdOrderByCreatedAtDesc(orderId);

        if (existingAttempts.stream().anyMatch(
                payment -> payment.getStatus() == PaymentStatus.SUCCESS)) {
            throw new BadRequestException("Order has already been paid");
        }

        // Reuse the outstanding attempt rather than creating duplicates on retries.
        Payment pendingAttempt = existingAttempts.stream()
            .filter(payment -> payment.getStatus() == PaymentStatus.PENDING)
            .findFirst()
            .orElse(null);

        if (pendingAttempt != null) {
            return toResponse(pendingAttempt);
        }

        Payment payment = Payment.builder()
            .order(order)
            .amount(order.getTotalAmount())
            .paymentMethod(paymentMethod)
            .status(PaymentStatus.PENDING)
            .transactionReference(generateTransactionReference())
            .build();

        return toResponse(paymentRepository.save(payment));
    }

    private String generateTransactionReference() {
        return "TXN-" + UUID.randomUUID()
            .toString()
            .replace("-", "")
            .toUpperCase();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long paymentId) {
        User user = getCurrentUser();

        Payment payment = paymentRepository
            .findByPaymentIdAndOrder_User_UserId(paymentId, user.getUserId())
            .orElseThrow(() -> new BadRequestException("Payment not found"));

        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsForOrder(Long orderId) {
        User user = getCurrentUser();

        orderRepository.findByOrderIdAndUser_UserId(orderId, user.getUserId())
            .orElseThrow(() -> new BadRequestException("Order not found"));

        return paymentRepository.findByOrder_OrderIdOrderByCreatedAtDesc(orderId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
            .paymentId(payment.getPaymentId())
            .orderId(payment.getOrder().getOrderId())
            .amount(payment.getAmount())
            .paymentMethod(payment.getPaymentMethod())
            .status(payment.getStatus())
            .transactionReference(payment.getTransactionReference())
            .createdAt(payment.getCreatedAt())
            .updatedAt(payment.getUpdatedAt())
            .build();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPaymentHistory() {
        User user = getCurrentUser();

        return paymentRepository
            .findByOrder_User_UserIdOrderByCreatedAtDesc(user.getUserId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private User getCurrentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BadRequestException("Authentication required");
        }

        String email = authentication.getName();
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new BadRequestException("User not found"));
    }

    @Transactional
    public PaymentResponse simulatePayment(Long paymentId, PaymentStatus outcome) {
        User user = getCurrentUser();

        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new BadRequestException("Payment not found"));

        if (!payment.getOrder().getUser().getUserId().equals(user.getUserId())) {
            throw new BadRequestException("Payment not found");
        }

        // Acquire the same order lock used by payment creation and cancellation,
        // then reload the payment state before applying the simulation result.
        Order order = orderRepository.findOwnedOrderForUpdate(
                payment.getOrder().getOrderId(), user.getUserId())
            .orElseThrow(() -> new BadRequestException("Payment not found"));

        // The payment was read before acquiring the order lock. Refresh both
        // managed entities after the lock is acquired to avoid stale state
        // when cancellation and payment simulation race.
        entityManager.refresh(order);
        entityManager.refresh(payment);

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BadRequestException(
                "Payment cannot be processed because the order is no longer awaiting payment"
            );
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new BadRequestException("Payment has already been processed");
        }

        if (outcome != PaymentStatus.SUCCESS && outcome != PaymentStatus.FAILED) {
            throw new BadRequestException("Payment outcome must be SUCCESS or FAILED");
        }

        payment.setStatus(outcome);
        return toResponse(paymentRepository.save(payment));
    }
}
