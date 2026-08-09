package com.shopsphere.ai.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import com.shopsphere.ai.dto.cart.AddToCartRequest;
import com.shopsphere.ai.dto.cart.CartResponse;
import com.shopsphere.ai.service.CartService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.shopsphere.ai.dto.cart.UpdateCartItemRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse addItem(
            @Valid @RequestBody
            AddToCartRequest request) {

        return cartService.addToCart(request);
    }
    
    @GetMapping
    public CartResponse getCart() {

        return cartService.getCart();
    }
    
    @PutMapping("/items/{cartItemId}")
    public CartResponse updateItem(
            @PathVariable Long cartItemId,
            @Valid @RequestBody
            UpdateCartItemRequest request) {

        return cartService.updateItem(
                cartItemId,
                request
        );
    }
    
    @DeleteMapping("/items/{cartItemId}")
    public CartResponse removeItem(
            @PathVariable Long cartItemId) {

        return cartService.removeItem(cartItemId);
    }
    
    @DeleteMapping
    public CartResponse clearCart() {

        return cartService.clearCart();
    }
}