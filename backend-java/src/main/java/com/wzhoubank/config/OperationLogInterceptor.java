package com.wzhoubank.config;

import com.wzhoubank.entity.OperationLog;
import com.wzhoubank.repository.OperationLogRepository;
import com.wzhoubank.security.SecurityUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OperationLogInterceptor implements HandlerInterceptor {

    private final OperationLogRepository operationLogRepository;

    private static final Map<String, String> OPERATION_TYPE_MAP = Map.of(
            "POST", "create",
            "PUT", "update",
            "PATCH", "update",
            "DELETE", "delete"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("_startTime", System.currentTimeMillis());
        request.setAttribute("_traceId", request.getHeader("X-Trace-Id") != null
                ? request.getHeader("X-Trace-Id") : UUID.randomUUID().toString());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof SecurityUser user) {
            request.setAttribute("_userId", user.getUserId());
            request.setAttribute("_userName", user.getUserName());
            request.setAttribute("_orgId", user.getOrgId());
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        String method = request.getMethod();
        if ("GET".equals(method) || "OPTIONS".equals(method) || "HEAD".equals(method)) {
            return;
        }

        String userId = (String) request.getAttribute("_userId");
        if (userId == null) {
            return;
        }

        try {
            String userName = (String) request.getAttribute("_userName");
            String orgId = (String) request.getAttribute("_orgId");
            Long startTime = (Long) request.getAttribute("_startTime");
            String traceId = (String) request.getAttribute("_traceId");
            int executionTime = startTime != null ? (int) (System.currentTimeMillis() - startTime) : 0;

            String uri = request.getRequestURI();
            String operationModule = extractModule(uri);

            OperationLog operationLog = new OperationLog();
            operationLog.setTraceId(traceId);
            operationLog.setUserId(userId);
            operationLog.setUserName(userName);
            operationLog.setOrgId(orgId);
            operationLog.setRequestId(UUID.randomUUID().toString());
            operationLog.setOperationType(OPERATION_TYPE_MAP.getOrDefault(method, "other"));
            operationLog.setOperationModule(operationModule);
            operationLog.setOperationDesc(method + " " + uri);
            operationLog.setRequestMethod(method);
            operationLog.setRequestUrl(uri);
            operationLog.setResponseCode(String.valueOf(response.getStatus()));
            operationLog.setOperationStatus(response.getStatus() >= 200 && response.getStatus() < 300
                    ? OperationLog.OperationStatus.success : OperationLog.OperationStatus.failure);
            operationLog.setClientIp(getClientIp(request));
            operationLog.setClientDevice(request.getHeader("User-Agent"));
            operationLog.setServerHost(request.getServerName());
            operationLog.setExecutionTime(executionTime);

            if (ex != null) {
                operationLog.setErrorMessage(ex.getMessage());
                operationLog.setOperationStatus(OperationLog.OperationStatus.failure);
            }

            operationLogRepository.save(operationLog);
        } catch (Exception e) {
            log.warn("Failed to save operation log: {}", e.getMessage());
        }
    }

    private String extractModule(String uri) {
        if (uri == null) return "unknown";
        String cleaned = uri.replace("/api/", "");
        String[] parts = cleaned.split("/");
        if (parts.length >= 2) {
            return parts[0];
        }
        return "unknown";
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
