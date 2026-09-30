package com.payflo.payflo.operations.entity;

import com.payflo.payflo.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "dlq_event")
public class DlqEvent extends BaseEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID merchantId;
    @OneToOne(fetch = FetchType.LAZY)
    private WebhookEvent webhookEvent;
    @Column(length = 1000)
    private String finalError;
    @JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> payload;
    private LocalDateTime movedToDlqAt;
    private LocalDateTime replayedAt;
}
