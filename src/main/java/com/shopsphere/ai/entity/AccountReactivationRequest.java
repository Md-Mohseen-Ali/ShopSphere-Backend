package com.shopsphere.ai.entity;

import java.time.LocalDateTime;

import com.shopsphere.ai.enums.ReactivationRequestStatus;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ACCOUNT_REACTIVATION_REQUESTS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountReactivationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "reactivation_request_seq")
    @SequenceGenerator(
            name = "reactivation_request_seq",
            sequenceName = "REACTIVATION_REQUEST_SEQ",
            allocationSize = 1
    )
    @Column(name = "REQUEST_ID")
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @Column(name = "REASON", length = 500, nullable = false)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 20, nullable = false)
    private ReactivationRequestStatus status;

    @Column(name = "REQUESTED_AT", nullable = false)
    private LocalDateTime requestedAt;

    @Column(name = "REVIEWED_AT")
    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "REVIEWED_BY")
    private User reviewedBy;

    @Column(name = "ADMIN_REMARK", length = 500)
    private String adminRemark;

    @PrePersist
    public void prePersist() {

        if (requestedAt == null) {
            requestedAt = LocalDateTime.now();
        }

        if (status == null) {
            status = ReactivationRequestStatus.PENDING;
        }
    }
}