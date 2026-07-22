package com.jahan.starterkit.modules.audit.service;

import com.jahan.starterkit.modules.audit.dto.AuditLogRequest;
import com.jahan.starterkit.modules.audit.entity.AuditLog;
import com.jahan.starterkit.modules.audit.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    // ===== Fields =====

    private final AuditLogRepository auditLogRepository;

    // ===== Constructor =====

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // ===== Public Methods =====

    public void log(AuditLogRequest request) {

        AuditLog auditLog = new AuditLog();

        auditLog.setUserId(request.getUserId());
        auditLog.setUsername(request.getUsername());
        auditLog.setAction(request.getAction());
        auditLog.setEntityName(request.getEntityName());
        auditLog.setEntityId(request.getEntityId());
        auditLog.setDescription(request.getDescription());
        auditLog.setIpAddress(request.getIpAddress());
        auditLog.setHttpMethod(request.getHttpMethod());
        auditLog.setEndpoint(request.getEndpoint());
        auditLog.setSuccess(request.isSuccess());
        auditLog.setCreatedAt(LocalDateTime.now());

        auditLogRepository.save(auditLog);
    }

}