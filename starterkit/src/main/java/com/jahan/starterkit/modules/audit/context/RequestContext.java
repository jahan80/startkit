package com.jahan.starterkit.modules.audit.context;

import com.jahan.starterkit.modules.audit.enums.AuditAction;
import lombok.Data;
import org.springframework.web.util.ContentCachingRequestWrapper;

@Data
public class RequestContext {
    private String username;
    private String ipAddress;
    private String httpMethod;
    private String endpoint;
    private String requestBody;
    private String responseBody;
    private String queryParams;
    private String userAgent;
    private AuditAction action;
    private String entityName;
    private Long entityId;
    private Long startTime;
    private boolean success;
    private String errorMessage;
    private String responseStatus;
    private Long duration;
    private ContentCachingRequestWrapper request;  // ← اضافه شد
}