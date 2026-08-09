package com.shopsphere.ai.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.shopsphere.ai.dto.payment.SimulatePaymentRequest;
import com.shopsphere.ai.dto.payment.PaymentResponse;
import com.shopsphere.ai.dto.payment.ProcessPaymentRequest;
import com.shopsphere.ai.service.PaymentService;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(
            @Valid @RequestBody
            ProcessPaymentRequest request) {

        PaymentResponse response =
        		paymentService.processPayment(
        		        request.getOrderId(),
        		        request.getPaymentMethod()
        		);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    
    @PostMapping("/{paymentId}/simulate")
    public ResponseEntity<PaymentResponse> simulatePayment(
            @PathVariable Long paymentId,
            @Valid @RequestBody
            SimulatePaymentRequest request) {

        return ResponseEntity.ok(
                paymentService.simulatePayment(
                        paymentId,
                        request.getOutcome()
                )
        );
    }
    
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPayment(
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                paymentService.getPayment(paymentId)
        );
    }
    
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<PaymentResponse>>
            getPaymentsForOrder(
                    @PathVariable Long orderId) {

        return ResponseEntity.ok(
                paymentService.getPaymentsForOrder(
                        orderId
                )
        );
    }
    
    @GetMapping("/history")
    public ResponseEntity<List<PaymentResponse>>
            getMyPaymentHistory() {

        return ResponseEntity.ok(
                paymentService.getMyPaymentHistory()
        );
    }
}