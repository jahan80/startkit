package com.jahan.starterkit.modules.audit.service;

import com.jahan.starterkit.modules.audit.dto.AuditLogRequest;
import com.jahan.starterkit.modules.audit.entity.AuditLog;
import com.jahan.starterkit.modules.audit.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(AuditLogRequest request) {
        try {
            AuditLog auditLog = new AuditLog();

            auditLog.setUserId(request.getUserId());
            auditLog.setUsername(request.getUsername() != null ? request.getUsername() : "anonymousUser");
            auditLog.setAction(request.getAction());
            auditLog.setEntityName(request.getEntityName());
            auditLog.setEntityId(request.getEntityId());
            auditLog.setDescription(request.getDescription());
            auditLog.setIpAddress(request.getIpAddress());
            auditLog.setHttpMethod(request.getHttpMethod());
            auditLog.setEndpoint(request.getEndpoint());
            auditLog.setSuccess(request.isSuccess());
            auditLog.setCreatedAt(LocalDateTime.now());

            // Request Body
            auditLog.setRequestBody(request.getRequestData());

            // ★ Response Body ★
            auditLog.setResponseBody(request.getResponseData());

            auditLog.setQueryParams(request.getQueryParams());
            auditLog.setUserAgent(request.getUserAgent());
            auditLog.setDuration(request.getDuration());
            auditLog.setResponseStatus(request.getResponseStatus());

            auditLogRepository.save(auditLog);

        } catch (Exception e) {
            log.error("Error saving audit log: {}", e.getMessage());
        }
    }
}