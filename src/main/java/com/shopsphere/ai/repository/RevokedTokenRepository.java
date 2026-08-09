package com.shopsphere.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere.ai.entity.RevokedToken;

public interface RevokedTokenRepository
        extends JpaRepository<RevokedToken, Long> {

    boolean existsByTokenId(String tokenId);
}