package com.shopsphere.ai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere.ai.entity.Cart;

public interface CartRepository
        extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUser_UserId(Long userId);
}