package com.shopsphere.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shopsphere.ai.entity.Order;

import jakarta.persistence.LockModeType;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderIdAndUser_UserId(Long orderId, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.orderId = :orderId and o.user.userId = :userId")
    Optional<Order> findOwnedOrderForUpdate(
        @Param("orderId") Long orderId,
        @Param("userId") Long userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.orderId = :orderId")
    Optional<Order> findOrderForUpdate(@Param("orderId") Long orderId);

    List<Order> findByUser_UserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByUser_UserIdAndItems_Product_ProductId(
        Long userId,
        Long productId
    );

    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
