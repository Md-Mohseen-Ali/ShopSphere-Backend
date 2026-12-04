package com.shopsphere.ai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.shopsphere.ai.entity.Order;
import com.shopsphere.ai.entity.Payment;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.OrderStatus;
import com.shopsphere.ai.enums.PaymentMethod;
import com.shopsphere.ai.enums.PaymentStatus;
import com.shopsphere.ai.enums.PasswordResetStatus;
import com.shopsphere.ai.dto.auth.ResetPasswordRequest;
import com.shopsphere.ai.entity.PasswordResetRequest;
import com.shopsphere.ai.repository.PasswordResetRequestRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.CartRepository;
import com.shopsphere.ai.repository.OrderRepository;
import com.shopsphere.ai.repository.PaymentRepository;
import com.shopsphere.ai.repository.ShippingAddressRepository;
import com.shopsphere.ai.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceWorkflowTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartRepository cartRepository;
    @Mock private UserRepository userRepository;
    @Mock private ShippingAddressRepository shippingAddressRepository;
    @Mock private PaymentRepository paymentRepository;

    @InjectMocks private OrderService orderService;

    @Test
    void placedOrderCannotBeConfirmedWithoutSuccessfulPayment() {
        Order order = placedOrder();
        when(orderRepository.findOrderForUpdate(41L)).thenReturn(Optional.of(order));
        when(paymentRepository.existsByOrder_OrderIdAndStatus(41L, PaymentStatus.SUCCESS))
            .thenReturn(false);

        assertThrows(
            BadRequestException.class,
            () -> orderService.updateOrderStatus(41L, OrderStatus.CONFIRMED)
        );
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void paidPlacedOrderCanBeConfirmed() {
        Order order = placedOrder();
        when(orderRepository.findOrderForUpdate(41L)).thenReturn(Optional.of(order));
        when(paymentRepository.existsByOrder_OrderIdAndStatus(41L, PaymentStatus.SUCCESS))
            .thenReturn(true);
        when(orderRepository.save(order)).thenReturn(order);

        var response = orderService.updateOrderStatus(41L, OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void placedOrderCannotSkipDirectlyToShipped() {
        Order order = placedOrder();
        when(orderRepository.findOrderForUpdate(41L)).thenReturn(Optional.of(order));

        assertThrows(
            BadRequestException.class,
            () -> orderService.updateOrderStatus(41L, OrderStatus.SHIPPED)
        );
        verify(paymentRepository, never())
            .existsByOrder_OrderIdAndStatus(41L, PaymentStatus.SUCCESS);
    }

    private Order placedOrder() {
        Order order = new Order();
        order.setOrderId(41L);
        order.setStatus(OrderStatus.PLACED);
        order.setTotalAmount(new BigDecimal("1499.00"));
        order.setItems(new ArrayList<>());
        return order;
    }
}

@ExtendWith(MockitoExtension.class)
class PaymentServiceWorkflowTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private PaymentService paymentService;

    @BeforeEach
    void authenticateCustomer() {
        User user = new User();
        user.setUserId(7L);
        user.setEmail("customer@example.com");

        when(userRepository.findByEmail("customer@example.com"))
            .thenReturn(Optional.of(user));

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "customer@example.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
            )
        );
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void paymentRetryReusesExistingPendingAttempt() {
        Order order = placedOrder();
        Payment existing = new Payment();
        existing.setPaymentId(93L);
        existing.setOrder(order);
        existing.setAmount(order.getTotalAmount());
        existing.setPaymentMethod(PaymentMethod.UPI);
        existing.setStatus(PaymentStatus.PENDING);
        existing.setTransactionReference("TXN-EXISTING");

        when(orderRepository.findOwnedOrderForUpdate(41L, 7L))
            .thenReturn(Optional.of(order));
        when(paymentRepository.findByOrder_OrderIdOrderByCreatedAtDesc(41L))
            .thenReturn(List.of(existing));

        var response = paymentService.processPayment(41L, PaymentMethod.CARD);

        assertEquals(93L, response.getPaymentId());
        assertEquals(PaymentStatus.PENDING, response.getStatus());
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void cancelledOrderCannotStartAnotherPaymentAttempt() {
        Order order = placedOrder();
        order.setStatus(OrderStatus.CANCELLED);

        when(orderRepository.findOwnedOrderForUpdate(41L, 7L))
            .thenReturn(Optional.of(order));

        assertThrows(
            BadRequestException.class,
            () -> paymentService.processPayment(41L, PaymentMethod.CARD)
        );
        verify(paymentRepository, never())
            .findByOrder_OrderIdOrderByCreatedAtDesc(41L);
    }

    private Order placedOrder() {
        Order order = new Order();
        order.setOrderId(41L);
        order.setStatus(OrderStatus.PLACED);
        order.setTotalAmount(new BigDecimal("1499.00"));
        return order;
    }
}

@ExtendWith(MockitoExtension.class)
class PasswordResetSessionInvalidationTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordResetRequestRepository passwordResetRequestRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private PasswordResetService passwordResetService;

    @Test
    void approvedPasswordResetIncrementsSessionVersion() {
        User user = new User();
        user.setUserId(7L);
        user.setEmail("customer@example.com");
        user.setPhoneNumber("9876543210");
        user.setPassword("old-hash");
        user.setSessionVersion(0);

        PasswordResetRequest approvedRequest = new PasswordResetRequest();
        approvedRequest.setResetId(55L);
        approvedRequest.setUser(user);
        approvedRequest.setStatus(PasswordResetStatus.APPROVED);

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setResetId(55L);
        request.setEmail("customer@example.com");
        request.setPhoneNumber("9876543210");
        request.setNewPassword("new-password");

        when(passwordResetRequestRepository.findById(55L))
            .thenReturn(Optional.of(approvedRequest));
        when(passwordEncoder.encode("new-password"))
            .thenReturn("new-hash");

        passwordResetService.resetPassword(request);

        assertEquals("new-hash", user.getPassword());
        assertEquals(1, user.getSessionVersion());
        assertEquals(PasswordResetStatus.USED, approvedRequest.getStatus());
    }
}
