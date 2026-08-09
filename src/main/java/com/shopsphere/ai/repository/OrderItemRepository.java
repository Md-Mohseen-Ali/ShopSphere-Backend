package com.shopsphere.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere.ai.entity.OrderItem;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {
}