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
import com.shopsphere.ai.enums.OrderStatus;
import com.shopsphere.ai.enums.PaymentStatus;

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

    @Query("""
        select case when count(o) > 0 then true else false end
        from Order o
        where o.user.userId = :userId
          and o.status = :requiredOrderStatus
          and exists (
              select p.paymentId
              from Payment p
              where p.order = o
                and p.status = :requiredPaymentStatus
          )
          and exists (
              select i.orderItemId
              from OrderItem i
              where i.order = o
                and i.product.productId = :productId
          )
        """)
    boolean existsVerifiedPurchase(
        @Param("userId") Long userId,
        @Param("productId") Long productId,
        @Param("requiredOrderStatus") OrderStatus requiredOrderStatus,
        @Param("requiredPaymentStatus") PaymentStatus requiredPaymentStatus
    );

    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
