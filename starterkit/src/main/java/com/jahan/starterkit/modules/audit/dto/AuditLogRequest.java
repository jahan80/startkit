package com.jahan.starterkit.modules.audit.dto;

import com.jahan.starterkit.modules.audit.enums.AuditAction;
import lombok.Data;

@Data
public class AuditLogRequest {
    private Long userId;
    private String username;
    private AuditAction action;
    private String entityName;
    private Long entityId;
    private String description;
    private String ipAddress;
    private String httpMethod;
    private String endpoint;
    private boolean success;
    private String requestData;
    private String responseData;      // ← Response Body
    private String queryParams;
    private String userAgent;
    private Long duration;
    private String responseStatus;
}