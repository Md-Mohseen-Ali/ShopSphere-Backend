package com.shopsphere.ai.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.ai.dto.cart.UpdateCartItemRequest;
import com.shopsphere.ai.dto.cart.AddToCartRequest;
import com.shopsphere.ai.dto.cart.CartItemResponse;
import com.shopsphere.ai.dto.cart.CartResponse;
import com.shopsphere.ai.entity.Cart;
import com.shopsphere.ai.entity.CartItem;
import com.shopsphere.ai.entity.Product;
import com.shopsphere.ai.entity.User;
import com.shopsphere.ai.enums.ProductStatus;
import com.shopsphere.ai.exception.BadRequestException;
import com.shopsphere.ai.repository.CartItemRepository;
import com.shopsphere.ai.repository.CartRepository;
import com.shopsphere.ai.repository.ProductRepository;
import com.shopsphere.ai.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // =========================================================
    // ADD TO CART
    // =========================================================

    @Transactional
    public CartResponse addToCart(
            AddToCartRequest request) {

        User user = getCurrentUser();

        Product product = productRepository
                .findById(request.getProductId())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Product not found"
                        )
                );

        // Product must be ACTIVE
        if (product.getStatus() != ProductStatus.ACTIVE) {

            throw new BadRequestException(
                    "Product is not available"
            );
        }

        // Product must have stock
        if (product.getStockQuantity() <= 0) {

            throw new BadRequestException(
                    "Product is out of stock"
            );
        }

        // Get existing cart or create one
        Cart cart = cartRepository
                .findByUser_UserId(user.getUserId())
                .orElseGet(() -> {

                    Cart newCart = new Cart();

                    newCart.setUser(user);

                    return cartRepository.save(newCart);
                });

        // Check whether this product already exists in cart
        CartItem existingItem =
                cartItemRepository
                        .findByCart_CartIdAndProduct_ProductId(
                                cart.getCartId(),
                                product.getProductId()
                        )
                        .orElse(null);

        int existingQuantity =
                existingItem == null
                        ? 0
                        : existingItem.getQuantity();

        int newQuantity =
                existingQuantity
                        + request.getQuantity();

        // Don't allow quantity beyond available stock
        if (newQuantity > product.getStockQuantity()) {

            throw new BadRequestException(
                    "Requested quantity exceeds available stock"
            );
        }

        if (existingItem == null) {

            // Product isn't in cart yet
            CartItem cartItem =
                    new CartItem();

            cartItem.setCart(cart);

            cartItem.setProduct(product);

            cartItem.setQuantity(
                    request.getQuantity()
            );

            cart.getItems().add(cartItem);

        } else {

            // Product already exists
            // Increase existing quantity
            existingItem.setQuantity(
                    newQuantity
            );
        }

        Cart saved =
                cartRepository.save(cart);

        return toResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public CartResponse getCart() {

        User user = getCurrentUser();

        Cart cart = cartRepository
                .findByUser_UserId(user.getUserId())
                .orElse(null);

        if (cart == null) {

            return CartResponse.builder()
                    .cartId(null)
                    .items(List.of())
                    .totalItems(0)
                    .totalAmount(BigDecimal.ZERO)
                    .build();
        }

        return toResponse(cart);
    }
    
    @Transactional
    public CartResponse updateItem(
            Long cartItemId,
            UpdateCartItemRequest request) {

        User user = getCurrentUser();

        Cart cart = cartRepository
                .findByUser_UserId(user.getUserId())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Cart not found"
                        )
                );

        CartItem cartItem = cartItemRepository
                .findById(cartItemId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Cart item not found"
                        )
                );

        // Prevent one customer modifying another customer's cart item
        if (!cartItem.getCart()
                .getCartId()
                .equals(cart.getCartId())) {

            throw new BadRequestException(
                    "Cart item not found"
            );
        }

        Product product = cartItem.getProduct();

        if (product.getStatus() != ProductStatus.ACTIVE) {

            throw new BadRequestException(
                    "Product is not available"
            );
        }

        if (request.getQuantity()
                > product.getStockQuantity()) {

            throw new BadRequestException(
                    "Requested quantity exceeds available stock"
            );
        }

        cartItem.setQuantity(
                request.getQuantity()
        );

        cartItemRepository.save(cartItem);

        return toResponse(cart);
    }

    
    @Transactional
    public CartResponse removeItem(Long cartItemId) {

        User user = getCurrentUser();

        Cart cart = cartRepository
                .findByUser_UserId(user.getUserId())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Cart not found"
                        )
                );

        CartItem cartItem = cartItemRepository
                .findById(cartItemId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Cart item not found"
                        )
                );

        // Make sure this item belongs to the current customer
        if (!cartItem.getCart()
                .getCartId()
                .equals(cart.getCartId())) {

            throw new BadRequestException(
                    "Cart item not found"
            );
        }

        cart.getItems().remove(cartItem);

        cartRepository.save(cart);

        return toResponse(cart);
    }
    
    @Transactional
    public CartResponse clearCart() {

        User user = getCurrentUser();

        Cart cart = cartRepository
                .findByUser_UserId(user.getUserId())
                .orElse(null);

        if (cart == null) {

            return CartResponse.builder()
                    .cartId(null)
                    .items(List.of())
                    .totalItems(0)
                    .totalAmount(BigDecimal.ZERO)
                    .build();
        }

        cart.getItems().clear();

        cartRepository.save(cart);

        return toResponse(cart);
    }
    // =========================================================
    // CURRENT AUTHENTICATED CUSTOMER
    // =========================================================

    private User getCurrentUser() {

        var authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(
                        authentication.getPrincipal()
                )) {

            throw new BadRequestException(
                    "Authentication required"
            );
        }

        String email =
                authentication.getName();

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"
                        )
                );
    }

    // =========================================================
    // ENTITY → RESPONSE
    // =========================================================

    private CartResponse toResponse(
            Cart cart) {

        List<CartItemResponse> items =
                cart.getItems()
                        .stream()
                        .map(item -> {

                            Product product =
                                    item.getProduct();

                            BigDecimal subtotal =
                                    product.getPrice()
                                            .multiply(
                                                    BigDecimal.valueOf(
                                                            item.getQuantity()
                                                    )
                                            );

                            return CartItemResponse
                                    .builder()
                                    .cartItemId(
                                            item.getCartItemId()
                                    )
                                    .productId(
                                            product.getProductId()
                                    )
                                    .productName(
                                            product.getName()
                                    )
                                    .imageUrl(
                                            product.getImageUrl()
                                    )
                                    .unitPrice(
                                            product.getPrice()
                                    )
                                    .quantity(
                                            item.getQuantity()
                                    )
                                    .subtotal(
                                            subtotal
                                    )
                                    .availableStock(
                                            product.getStockQuantity()
                                    )
                                    .build();
                        })
                        .toList();

        int totalItems =
                items.stream()
                        .mapToInt(
                                CartItemResponse::getQuantity
                        )
                        .sum();

        BigDecimal totalAmount =
                items.stream()
                        .map(
                                CartItemResponse::getSubtotal
                        )
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        return CartResponse
                .builder()
                .cartId(
                        cart.getCartId()
                )
                .items(
                        items
                )
                .totalItems(
                        totalItems
                )
                .totalAmount(
                        totalAmount
                )
                .build();
    }
}