package com.shopsphere.ai.controller;

import java.util.List; 

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import com.shopsphere.ai.dto.order.OrderDetailResponse;
import com.shopsphere.ai.dto.order.OrderResponse;
import com.shopsphere.ai.dto.order.PlaceOrderRequest;

import jakarta.validation.Valid;
import com.shopsphere.ai.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody
            PlaceOrderRequest request) {

        OrderResponse response =
                orderService.placeOrder(
                        request.getAddressId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping
    public ResponseEntity<List<OrderResponse>>
            getMyOrders() {

        return ResponseEntity.ok(
                orderService.getMyOrders()
        );
    }
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailResponse> getOrderDetail(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.getOrderDetail(orderId)
        );
    }
    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.cancelOrder(orderId)
        );
    }
}