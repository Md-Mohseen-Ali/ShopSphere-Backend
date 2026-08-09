package com.shopsphere.ai.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import com.shopsphere.ai.entity.Order;
import java.util.Optional;
import java.util.List;
public interface OrderRepository
        extends JpaRepository<Order, Long> {
	Optional<Order> findByOrderIdAndUser_UserId(
	        Long orderId,
	        Long userId
	);
	
	List<Order> findByUser_UserIdOrderByCreatedAtDesc(
	        Long userId
	);
	
	boolean existsByUser_UserIdAndItems_Product_ProductId(
	        Long userId,
	        Long productId
	);
	
	Page<Order> findAllByOrderByCreatedAtDesc(
	        Pageable pageable
	);
}