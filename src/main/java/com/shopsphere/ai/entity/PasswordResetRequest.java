package com.shopsphere.ai.entity;

import java.time.LocalDateTime;

import com.shopsphere.ai.enums.PasswordResetStatus;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "PASSWORD_RESET_REQUESTS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordResetRequest {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "password_reset_seq"
    )
    @SequenceGenerator(
        name = "password_reset_seq",
        sequenceName = "PASSWORD_RESET_SEQ",
        allocationSize = 1
    )
    @Column(name = "RESET_ID")
    private Long resetId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private PasswordResetStatus status;

    @Column(name = "REQUESTED_AT", nullable = false)
    private LocalDateTime requestedAt;

    @Column(name = "REVIEWED_AT")
    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "REVIEWED_BY")
    private User reviewedBy;

    @Column(name = "ADMIN_REMARK", length = 500)
    private String adminRemark;

    @Column(name = "RESET_CODE_HASH", length = 100)
    private String resetCodeHash;

    @Column(name = "RESET_CODE_EXPIRES_AT")
    private LocalDateTime resetCodeExpiresAt;

    @Column(name = "USED_AT")
    private LocalDateTime usedAt;

    @PrePersist
    public void prePersist() {

        if (requestedAt == null) {
            requestedAt = LocalDateTime.now();
        }

        if (status == null) {
            status = PasswordResetStatus.PENDING;
        }
    }
}