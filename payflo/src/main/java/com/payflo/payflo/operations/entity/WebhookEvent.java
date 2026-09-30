package com.payflo.payflo.operations.entity;

import com.payflo.payflo.common.entity.BaseEntity;
import com.payflo.payflo.common.enums.WebhookEventStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "webhook_event")
public class WebhookEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID merchantId;
    @Column(nullable = false, length = 100)
    private String eventType;
    @JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> payload;
    @Column(nullable = false, length = 200)
    private String targetUrl;
    @Column(nullable = false)
    private String signature;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WebhookEventStatus status;
    @Column(nullable = false)
    private Integer attempts = 0;
    private LocalDateTime nextRetryAt;
    private LocalDateTime lastAttemptAt;
    private Integer lastRespnseCode;
    private String lastResponseBody;
    private LocalDateTime deliveredAt;
    
}
