package com.jahan.starterkit.shared.config;

import com.jahan.starterkit.modules.audit.context.RequestContext;
import com.jahan.starterkit.modules.audit.context.RequestContextHolder;
import com.jahan.starterkit.modules.audit.dto.AuditLogRequest;
import com.jahan.starterkit.modules.audit.enums.AuditAction;
import com.jahan.starterkit.modules.audit.service.AuditLogService;
import com.jahan.starterkit.shared.wrapper.CachedBodyHttpServletRequest;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@Order(1)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Autowired
    private AuditLogService auditLogService;

    private static final ThreadLocal<RequestContext> contextHolder = new ThreadLocal<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // استفاده از Wrapper سفارشی برای Request
        CachedBodyHttpServletRequest cachedBodyRequest = new CachedBodyHttpServletRequest(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        // ایجاد Context
        RequestContext context = createContext(cachedBodyRequest);
        contextHolder.set(context);

        long startTime = System.currentTimeMillis();

        try {
            // ادامه پردازش با Wrapper
            filterChain.doFilter(cachedBodyRequest, responseWrapper);

            // ثبت لاگ بعد از پردازش (موفق)
            long duration = System.currentTimeMillis() - startTime;

            // استخراج Request Body
            String requestBody = cachedBodyRequest.getBodyAsString();
            context.setRequestBody(maskSensitiveData(requestBody));

            // ★ استخراج Response Body ★
            String responseBody = extractResponseBody(responseWrapper);
            context.setResponseBody(responseBody);

            saveLog(cachedBodyRequest, responseWrapper, context, duration, null);

            // کپی Response Body به پاسخ اصلی (مهم!)
            responseWrapper.copyBodyToResponse();

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;

            String requestBody = cachedBodyRequest.getBodyAsString();
            context.setRequestBody(maskSensitiveData(requestBody));

            // ★ استخراج Response Body در صورت خطا ★
            String responseBody = extractResponseBody(responseWrapper);
            context.setResponseBody(responseBody);

            saveLog(cachedBodyRequest, responseWrapper, context, duration, e);
            responseWrapper.copyBodyToResponse();
            throw e;
        } finally {
            contextHolder.remove();
        }
    }

    /**
     * ★ استخراج Response Body از ContentCachingResponseWrapper ★
     */
    private String extractResponseBody(ContentCachingResponseWrapper wrapper) {
        if (wrapper == null) {
            return null;
        }
        try {
            byte[] content = wrapper.getContentAsByteArray();
            if (content != null && content.length > 0) {
                String body = new String(content, StandardCharsets.UTF_8);
                // مخفی کردن اطلاعات حساس در Response (اختیاری)
                return maskSensitiveData(body);
            }
        } catch (Exception e) {
            log.debug("Could not extract response body: {}", e.getMessage());
        }
        return null;
    }

    private RequestContext createContext(HttpServletRequest request) {
        RequestContext context = new RequestContext();
        context.setStartTime(System.currentTimeMillis());
        context.setIpAddress(getClientIp(request));
        context.setHttpMethod(request.getMethod());
        context.setEndpoint(request.getRequestURI());
        context.setQueryParams(request.getQueryString());
        context.setUserAgent(request.getHeader("User-Agent"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {
            context.setUsername(authentication.getName());
        } else {
            context.setUsername("anonymousUser");
        }

        context.setAction(determineAction(request));
        return context;
    }

    private void saveLog(HttpServletRequest request, HttpServletResponse response,
                         RequestContext context, long duration, Exception error) {
        try {
            boolean success = error == null && response.getStatus() < 400;
            String responseStatus = String.valueOf(response.getStatus());

            AuditLogRequest auditRequest = new AuditLogRequest();
            auditRequest.setUsername(context.getUsername());
            auditRequest.setIpAddress(context.getIpAddress());
            auditRequest.setHttpMethod(context.getHttpMethod());
            auditRequest.setEndpoint(context.getEndpoint());
            auditRequest.setAction(context.getAction());
            auditRequest.setDescription(buildDescription(context, success, error));
            auditRequest.setSuccess(success);
            auditRequest.setRequestData(context.getRequestBody());
            auditRequest.setResponseData(context.getResponseBody());  // ★ Response Body ذخیره می‌شود ★
            auditRequest.setResponseStatus(responseStatus);
            auditRequest.setDuration(duration);
            auditRequest.setQueryParams(context.getQueryParams());
            auditRequest.setUserAgent(context.getUserAgent());

            auditLogService.log(auditRequest);

            log.info("📝 Request: {} {} - Status: {} - Duration: {}ms - Success: {}",
                    context.getHttpMethod(), context.getEndpoint(), responseStatus, duration, success);

        } catch (Exception e) {
            log.error("Error saving audit log: {}", e.getMessage());
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && (ip.equals("0:0:0:0:0:0:0:1") || ip.equals("::1"))) {
            ip = "127.0.0.1";
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null ? ip : "unknown";
    }

    private String maskSensitiveData(String body) {
        if (body == null) {
            return null;
        }
        return body.replaceAll("\"password\"\\s*:\\s*\"[^\"]*\"", "\"password\":\"***HIDDEN***\"")
                .replaceAll("\"passwordConfirmation\"\\s*:\\s*\"[^\"]*\"", "\"passwordConfirmation\":\"***HIDDEN***\"");
    }

    private AuditAction determineAction(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();

        if (path.contains("/auth/login")) {
            return AuditAction.LOGIN;
        }
        if (path.contains("/auth/register")) {
            return AuditAction.REGISTER;
        }
        if (path.contains("/auth/logout")) {
            return AuditAction.LOGOUT;
        }
        if (path.contains("/auth/me")) {
            return AuditAction.PROFILE_VIEW;
        }
        if (method.equals("POST") && path.contains("/api/")) {
            return AuditAction.CREATE;
        }
        if (method.equals("PUT") || method.equals("PATCH")) {
            return AuditAction.UPDATE;
        }
        if (method.equals("DELETE")) {
            return AuditAction.DELETE;
        }
        return AuditAction.VIEW;
    }

    private String buildDescription(RequestContext context, boolean success, Exception error) {
        StringBuilder desc = new StringBuilder();
        desc.append(context.getHttpMethod()).append(" ").append(context.getEndpoint());

        if (context.getUsername() != null && !"anonymousUser".equals(context.getUsername())) {
            desc.append(" by ").append(context.getUsername());
        }

        if (success) {
            desc.append(" - Success");
        } else {
            desc.append(" - Failed");
            if (error != null) {
                desc.append(": ").append(error.getMessage());
            }
        }
        return desc.toString();
    }
}