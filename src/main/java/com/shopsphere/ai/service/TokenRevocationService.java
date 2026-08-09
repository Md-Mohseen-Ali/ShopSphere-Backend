package com.shopsphere.ai.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.ai.entity.RevokedToken;
import com.shopsphere.ai.repository.RevokedTokenRepository;
import com.shopsphere.ai.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TokenRevocationService {

    private final RevokedTokenRepository revokedTokenRepository;
    private final JwtService jwtService;

    @Transactional
    public void revoke(String token) {

        String tokenId = jwtService.extractTokenId(token);

        if (tokenId == null) {
            return;
        }

        if (revokedTokenRepository.existsByTokenId(tokenId)) {
            return;
        }

        Date expiration = jwtService.extractExpiration(token);

        LocalDateTime expiresAt = expiration.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        RevokedToken revokedToken = RevokedToken.builder()
                .tokenId(tokenId)
                .expiresAt(expiresAt)
                .build();

        revokedTokenRepository.save(revokedToken);
    }

    @Transactional(readOnly = true)
    public boolean isRevoked(String token) {

        String tokenId;

        try {
            tokenId = jwtService.extractTokenId(token);
        } catch (Exception ex) {
            return false;
        }

        return tokenId != null
                && revokedTokenRepository.existsByTokenId(tokenId);
    }
}