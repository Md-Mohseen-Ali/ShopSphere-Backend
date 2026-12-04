package com.shopsphere.ai.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.dto.order.OrderDetailResponse;
import com.shopsphere.ai.dto.order.OrderItemResponse;
import com.shopsphere.ai.dto.order.OrderResponse;
import com.shopsphere.ai.entity.Cart;
import com.shopsphere.ai.entity.CartItem;
import com.shopsphere.ai.entity.Order;
import com.shopsphere.ai.entity.OrderItem;
import com.shopsphere.ai.entity.Payment;
import com.shopsphere.ai.entity.Product;
import com.shopsphere.ai.entity.ShippingAddress;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.OrderStatus;
import com.shopsphere.ai.enums.PaymentStatus;
import com.shopsphere.ai.enums.ProductStatus;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.CartRepository;
import com.shopsphere.ai.repository.OrderRepository;
import com.shopsphere.ai.repository.PaymentRepository;
import com.shopsphere.ai.repository.ShippingAddressRepository;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ShippingAddressRepository shippingAddressRepository;
    private final PaymentRepository paymentRepository;

    @Transactional
    public OrderResponse placeOrder(Long addressId) {
        User user = getCurrentUser();
        ShippingAddress address = shippingAddressRepository
            .findByAddressIdAndUser_UserId(addressId, user.getUserId())
            .orElseThrow(() -> new BadRequestException("Shipping address not found"));

        Cart cart = cartRepository.findByUser_UserId(user.getUserId())
            .orElseThrow(() -> new BadRequestException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PLACED);
        order.setShippingFullName(address.getFullName());
        order.setShippingPhoneNumber(address.getPhoneNumber());
        order.setShippingAddressLine1(address.getAddressLine1());
        order.setShippingAddressLine2(address.getAddressLine2());
        order.setShippingCity(address.getCity());
        order.setShippingState(address.getState());
        order.setShippingPostalCode(address.getPostalCode());
        order.setShippingCountry(address.getCountry());

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();

            if (product.getStatus() != ProductStatus.ACTIVE) {
                throw new BadRequestException(
                    product.getName() + " is no longer available"
                );
            }

            if (quantity > product.getStockQuantity()) {
                throw new BadRequestException(
                    "Insufficient stock for " + product.getName()
                );
            }

            BigDecimal subtotal = product.getPrice()
                .multiply(BigDecimal.valueOf(quantity));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setQuantity(quantity);
            orderItem.setSubtotal(subtotal);
            orderItems.add(orderItem);

            totalAmount = totalAmount.add(subtotal);
            product.setStockQuantity(product.getStockQuantity() - quantity);
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);

        Order saved = orderRepository.save(order);
        cart.getItems().clear();
        cartRepository.save(cart);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAllByOrderByCreatedAtDesc(pageable)
            .map(this::toResponse);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        if (newStatus == null) {
            throw new BadRequestException("Order status is required");
        }

        Order order = orderRepository.findOrderForUpdate(orderId)
            .orElseThrow(() -> new BadRequestException("Order not found"));

        OrderStatus currentStatus = order.getStatus();

        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new BadRequestException(
                "Invalid order status transition from " + currentStatus + " to " + newStatus
            );
        }

        if (newStatus == OrderStatus.CONFIRMED) {
            boolean paymentSuccessful = paymentRepository
                .existsByOrder_OrderIdAndStatus(orderId, PaymentStatus.SUCCESS);

            if (!paymentSuccessful) {
                throw new BadRequestException(
                    "An order must have a successful payment before it can be confirmed"
                );
            }
        }

        order.setStatus(newStatus);
        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        User user = getCurrentUser();

        Order order = orderRepository.findOwnedOrderForUpdate(
                orderId, user.getUserId()
            )
            .orElseThrow(() -> new BadRequestException("Order not found"));

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BadRequestException("Only a placed order can be cancelled");
        }

        boolean paymentSuccessful = paymentRepository
            .existsByOrder_OrderIdAndStatus(orderId, PaymentStatus.SUCCESS);

        if (paymentSuccessful) {
            throw new BadRequestException("Paid order cannot be cancelled");
        }

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }

        // A pending attempt must not be allowed to succeed after cancellation.
        List<Payment> attempts =
            paymentRepository.findByOrder_OrderIdOrderByCreatedAtDesc(orderId);

        for (Payment attempt : attempts) {
            if (attempt.getStatus() == PaymentStatus.PENDING) {
                attempt.setStatus(PaymentStatus.FAILED);
            }
        }
        paymentRepository.saveAll(attempts);

        order.setStatus(OrderStatus.CANCELLED);
        return toResponse(orderRepository.save(order));
    }

    private boolean isValidStatusTransition(OrderStatus current, OrderStatus next) {
        return switch (current) {
            case PLACED -> next == OrderStatus.CONFIRMED;
            case CONFIRMED -> next == OrderStatus.SHIPPED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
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

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        User user = getCurrentUser();
        return orderRepository.findByUser_UserIdOrderByCreatedAtDesc(user.getUserId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems()
            .stream()
            .map(item -> OrderItemResponse.builder()
                .orderItemId(item.getOrderItemId())
                .productId(item.getProduct().getProductId())
                .productName(item.getProductName())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build())
            .toList();

        int totalItems = items.stream()
            .mapToInt(OrderItemResponse::getQuantity)
            .sum();

        return OrderResponse.builder()
            .orderId(order.getOrderId())
            .status(order.getStatus())
            .items(items)
            .totalItems(totalItems)
            .totalAmount(order.getTotalAmount())
            .createdAt(order.getCreatedAt())
            .build();
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetail(Long orderId) {
        User user = getCurrentUser();

        Order order = orderRepository
            .findByOrderIdAndUser_UserId(orderId, user.getUserId())
            .orElseThrow(() -> new BadRequestException("Order not found"));

        PaymentStatus paymentStatus = paymentRepository
            .findFirstByOrder_OrderIdOrderByCreatedAtDesc(orderId)
            .map(Payment::getStatus)
            .orElse(null);

        List<OrderItemResponse> items = order.getItems()
            .stream()
            .map(item -> OrderItemResponse.builder()
                .orderItemId(item.getOrderItemId())
                .productId(item.getProduct().getProductId())
                .productName(item.getProductName())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build())
            .toList();

        int totalItems = items.stream()
            .mapToInt(OrderItemResponse::getQuantity)
            .sum();

        return OrderDetailResponse.builder()
            .orderId(order.getOrderId())
            .status(order.getStatus())
            .items(items)
            .totalItems(totalItems)
            .totalAmount(order.getTotalAmount())
            .createdAt(order.getCreatedAt())
            .paymentStatus(paymentStatus)
            .shippingFullName(order.getShippingFullName())
            .shippingPhoneNumber(order.getShippingPhoneNumber())
            .shippingAddressLine1(order.getShippingAddressLine1())
            .shippingAddressLine2(order.getShippingAddressLine2())
            .shippingCity(order.getShippingCity())
            .shippingState(order.getShippingState())
            .shippingPostalCode(order.getShippingPostalCode())
            .shippingCountry(order.getShippingCountry())
            .build();
    }
}
