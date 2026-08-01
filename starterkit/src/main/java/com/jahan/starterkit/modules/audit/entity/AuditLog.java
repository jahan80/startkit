package com.jahan.starterkit.modules.audit.entity;

import com.jahan.starterkit.modules.audit.enums.AuditAction;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
@Data
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    private String username;

    @Enumerated(EnumType.STRING)
    private AuditAction action;

    @Column(name = "entity_name")
    private String entityName;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "http_method")
    private String httpMethod;

    private String endpoint;
    private boolean success;

    @Column(name = "request_body", columnDefinition = "TEXT")
    private String requestBody;

    @Column(name = "response_body", columnDefinition = "TEXT")  // ← Response Body
    private String responseBody;

    @Column(name = "query_params")
    private String queryParams;

    @Column(name = "user_agent")
    private String userAgent;

    private Long duration;

    @Column(name = "response_status")
    private String responseStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}