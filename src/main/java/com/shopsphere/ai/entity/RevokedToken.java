package com.shopsphere.ai.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "REVOKED_TOKENS",
    indexes = {
        @Index(
            name = "IDX_REVOKED_TOKEN_JTI",
            columnList = "TOKEN_ID",
            unique = true
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevokedToken {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "revoked_token_seq"
    )
    @SequenceGenerator(
        name = "revoked_token_seq",
        sequenceName = "REVOKED_TOKEN_SEQ",
        allocationSize = 1
    )
    @Column(name = "ID")
    private Long id;

    @Column(
        name = "TOKEN_ID",
        nullable = false,
        unique = true,
        length = 36
    )
    private String tokenId;

    @Column(name = "EXPIRES_AT", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "REVOKED_AT", nullable = false)
    private LocalDateTime revokedAt;

    @PrePersist
    public void prePersist() {
        if (revokedAt == null) {
            revokedAt = LocalDateTime.now();
        }
    }
}