package com.wzhoubank.service.impl;

import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.entity.OperationLog;
import com.wzhoubank.repository.OperationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogService {

    private final OperationLogRepository logRepository;

    public ApiResponse<PageResponse<Map<String, Object>>> getLogs(int page, int pageSize,
            String userId, String operationType, String operationModule,
            String operationStatus, String startDate, String endDate) {

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        OperationLog.OperationStatus status = null;
        if (operationStatus != null && !operationStatus.isEmpty()) {
            try {
                status = OperationLog.OperationStatus.valueOf(operationStatus);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid operationStatus: {}", operationStatus);
            }
        }

        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;
        if (startDate != null && !startDate.isEmpty()) {
            startDateTime = LocalDate.parse(startDate).atStartOfDay();
        }
        if (endDate != null && !endDate.isEmpty()) {
            endDateTime = LocalDate.parse(endDate).atTime(LocalTime.MAX);
        }

        boolean hasFilters = (userId != null && !userId.isEmpty())
                || (operationType != null && !operationType.isEmpty())
                || (operationModule != null && !operationModule.isEmpty())
                || status != null
                || startDateTime != null
                || endDateTime != null;

        Page<OperationLog> logPage;
        if (hasFilters) {
            logPage = logRepository.findByFilters(
                    isBlank(userId) ? null : userId,
                    isBlank(operationType) ? null : operationType,
                    isBlank(operationModule) ? null : operationModule,
                    status,
                    startDateTime,
                    endDateTime,
                    pageable);
        } else {
            logPage = logRepository.findAll(pageable);
        }

        List<Map<String, Object>> items = logPage.getContent().stream().map(this::toLogMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, logPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<Map<String, Object>> getLogStatistics() {
        List<Object[]> typeCounts = logRepository.countByOperationType();
        List<Map<String, Object>> typeStats = new ArrayList<>();
        for (Object[] row : typeCounts) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("type", row[0].toString());
            stat.put("count", (Long) row[1]);
            typeStats.add(stat);
        }

        List<Object[]> moduleCounts = logRepository.countByOperationModule();
        List<Map<String, Object>> moduleStats = new ArrayList<>();
        int moduleLimit = 0;
        for (Object[] row : moduleCounts) {
            if (moduleLimit >= 10) break;
            Map<String, Object> stat = new HashMap<>();
            stat.put("module", row[0].toString());
            stat.put("count", (Long) row[1]);
            moduleStats.add(stat);
            moduleLimit++;
        }

        List<Object[]> statusCounts = logRepository.countByOperationStatus();
        List<Map<String, Object>> statusStats = new ArrayList<>();
        for (Object[] row : statusCounts) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("status", row[0].toString());
            stat.put("count", (Long) row[1]);
            statusStats.add(stat);
        }

        LocalDateTime thirtyDaysAgo = LocalDate.now().minusDays(30).atStartOfDay();
        List<Object[]> dailyCounts = logRepository.countByDate(thirtyDaysAgo);
        List<Map<String, Object>> dailyStats = new ArrayList<>();
        for (Object[] row : dailyCounts) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("date", row[0].toString());
            stat.put("count", (Long) row[1]);
            dailyStats.add(stat);
        }

        long totalLogs = logRepository.count();
        long todayLogs = logRepository.countByCreatedAtBetween(
                LocalDate.now().atStartOfDay(),
                LocalDate.now().atTime(LocalTime.MAX));

        Map<String, Object> result = new HashMap<>();
        result.put("totalLogs", totalLogs);
        result.put("todayLogs", todayLogs);
        result.put("typeStats", typeStats);
        result.put("moduleStats", moduleStats);
        result.put("statusStats", statusStats);
        result.put("dailyStats", dailyStats);
        result.put("operationTypeCounts", typeStats);

        return ApiResponse.success(result);
    }

    public ApiResponse<PageResponse<Map<String, Object>>> getErrorLogs(int page, int pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OperationLog> logPage = logRepository.findErrorLogs(pageable);
        List<Map<String, Object>> items = logPage.getContent().stream().map(this::toLogMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, logPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<PageResponse<Map<String, Object>>> getUserLogs(String userId, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OperationLog> logPage = logRepository.findByUserId(userId, pageable);
        List<Map<String, Object>> items = logPage.getContent().stream().map(this::toLogMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, logPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    private Map<String, Object> toLogMap(OperationLog logEntry) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", logEntry.getId());
        map.put("logId", logEntry.getId());
        map.put("traceId", logEntry.getTraceId());
        map.put("userId", logEntry.getUserId());
        map.put("userName", logEntry.getUserName());
        map.put("orgId", logEntry.getOrgId());
        map.put("orgName", logEntry.getOrgName());
        map.put("operationType", logEntry.getOperationType());
        map.put("operationModule", logEntry.getOperationModule());
        map.put("operationDesc", logEntry.getOperationDesc());
        map.put("requestMethod", logEntry.getRequestMethod());
        map.put("requestUrl", logEntry.getRequestUrl());
        map.put("requestParams", logEntry.getRequestParams());
        map.put("requestBody", logEntry.getRequestBody());
        map.put("operationStatus", logEntry.getOperationStatus() != null
                ? logEntry.getOperationStatus().name() : null);
        map.put("errorCode", logEntry.getErrorCode());
        map.put("errorMessage", logEntry.getErrorMessage());
        map.put("clientIp", logEntry.getClientIp());
        map.put("clientDevice", logEntry.getClientDevice());
        map.put("executionTime", logEntry.getExecutionTime());
        map.put("createdAt", logEntry.getCreatedAt());
        return map;
    }

    private boolean isBlank(String str) {
        return str == null || str.isEmpty();
    }
}
