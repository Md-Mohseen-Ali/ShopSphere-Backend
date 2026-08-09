package com.shopsphere.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere.ai.entity.ShippingAddress;

public interface ShippingAddressRepository
        extends JpaRepository<ShippingAddress, Long> {

    List<ShippingAddress> findByUser_UserIdOrderByAddressIdDesc(
            Long userId
    );

    Optional<ShippingAddress>
            findByAddressIdAndUser_UserId(
                    Long addressId,
                    Long userId
            );
}