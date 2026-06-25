package com.wzhoubank.service.impl;

import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.entity.Customer;
import com.wzhoubank.entity.PoolOperationLog;
import com.wzhoubank.repository.CustomerRepository;
import com.wzhoubank.repository.PoolOperationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PoolMonitorService {

    private final PoolOperationLogRepository operationLogRepository;
    private final CustomerRepository customerRepository;

    public ApiResponse<Map<String, Object>> getMonitorOverview() {
        LocalDateTime today = LocalDate.now().atStartOfDay();
        LocalDateTime yesterday = today.minusDays(1);
        LocalDateTime sevenDaysAgo = today.minusDays(7);

        long publicPoolTotal = customerRepository.countByManagerIdIsNull();
        long todayNewInPool = operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.AUTO_RETURN, today)
                + operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.FORCE_RETURN, today)
                + operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.PROTECTION_RELEASE, today)
                + operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.RESIGN_RETURN, today);
        long yesterdayNewInPool = operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.AUTO_RETURN, yesterday)
                + operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.FORCE_RETURN, yesterday)
                + operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.PROTECTION_RELEASE, yesterday)
                + operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.RESIGN_RETURN, yesterday);
        long todayClaimed = operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.CLAIM, today);
        long yesterdayClaimed = operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.CLAIM, yesterday);

        long upcomingReturn = countUpcomingReturns();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("publicPoolTotal", publicPoolTotal);
        stats.put("publicPoolChange", todayNewInPool - yesterdayNewInPool);
        stats.put("todayNewInPool", todayNewInPool);
        stats.put("todayNewChange", (int)(todayNewInPool - yesterdayNewInPool));
        stats.put("upcomingReturn", upcomingReturn);
        stats.put("upcomingReturnChange", Math.max(0, (int)(upcomingReturn / 3)));
        stats.put("todayClaimed", todayClaimed);
        stats.put("todayClaimedChange", (int)(todayClaimed - yesterdayClaimed));

        return ApiResponse.success(stats);
    }

    public ApiResponse<List<Map<String, Object>>> getRecentFlowLogs(int days) {
        LocalDateTime since = LocalDate.now().atStartOfDay().minusDays(days);
        List<PoolOperationLog> logs = operationLogRepository.findRecentLogs(since);

        List<Map<String, Object>> result = logs.stream()
                .map(this::toFlowLogMap)
                .collect(Collectors.toList());

        return ApiResponse.success(result);
    }

    public ApiResponse<List<Map<String, Object>>> getFlowLogsByType(String operationType) {
        PoolOperationLog.OperationType type = PoolOperationLog.OperationType.valueOf(operationType);
        List<PoolOperationLog> logs = operationLogRepository.findByTypeOrderByCreatedAtDesc(type);
        List<Map<String, Object>> result = logs.stream()
                .map(this::toFlowLogMap)
                .collect(Collectors.toList());
        return ApiResponse.success(result);
    }

    public ApiResponse<Map<String, Object>> getFlowTrend(int days) {
        Map<String, Object> trend = new LinkedHashMap<>();
        List<String> dates = new ArrayList<>();
        List<Long> inPoolCounts = new ArrayList<>();
        List<Long> outPoolCounts = new ArrayList<>();
        List<Long> claimCounts = new ArrayList<>();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

            dates.add(date.toString());

            long inCount = operationLogRepository.countBetween(dayStart, dayEnd)
                    - operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.CLAIM, dayStart)
                    + operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.CLAIM, dayEnd);
            long outCount = operationLogRepository.countBetween(dayStart, dayEnd) - inCount;
            long claimCount = operationLogRepository.countByTypeSince(PoolOperationLog.OperationType.CLAIM, dayStart);

            inPoolCounts.add(inCount);
            outPoolCounts.add(outCount);
            claimCounts.add(claimCount);
        }

        trend.put("dates", dates);
        trend.put("inPoolCounts", inPoolCounts);
        trend.put("outPoolCounts", outPoolCounts);
        trend.put("claimCounts", claimCounts);

        return ApiResponse.success(trend);
    }

    public ApiResponse<List<Map<String, Object>>> getManagerDistribution() {
        List<Customer> managedCustomers = customerRepository.findByManagerIdNotNull();

        Map<String, List<Customer>> byManager = managedCustomers.stream()
                .filter(c -> c.getManagerId() != null)
                .collect(Collectors.groupingBy(Customer::getManagerId));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<Customer>> entry : byManager.entrySet()) {
            Map<String, Object> managerStat = new LinkedHashMap<>();
            managerStat.put("managerId", entry.getKey());
            managerStat.put("name", entry.getKey());
            managerStat.put("clientCount", entry.getValue().size());
            managerStat.put("protectedCount", entry.getValue().stream()
                    .filter(c -> c.getUpdatedAt() != null && c.getUpdatedAt().isAfter(LocalDateTime.now().minusDays(15)))
                    .count());
            managerStat.put("strongIntentionCount", 0);
            managerStat.put("warningCount", 0);
            result.add(managerStat);
        }

        result.sort((a, b) -> Long.compare((long) b.get("clientCount"), (long) a.get("clientCount")));
        return ApiResponse.success(result);
    }

    public ApiResponse<List<Map<String, Object>>> getUpcomingReturns() {
        List<Customer> managedCustomers = customerRepository.findByManagerIdNotNull();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Customer customer : managedCustomers) {
            if (customer.getUpdatedAt() != null) {
                long daysSinceUpdate = java.time.Duration.between(customer.getUpdatedAt(), LocalDateTime.now()).toDays();
                if (daysSinceUpdate >= 25) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("customerId", customer.getId());
                    item.put("name", customer.getCustomerName());
                    item.put("managerName", customer.getManagerId());
                    item.put("lastVisit", customer.getUpdatedAt().toLocalDate().toString());
                    item.put("warningDate", LocalDate.now().plusDays(Math.max(0, 30 - daysSinceUpdate)).toString());
                    result.add(item);
                }
            }
        }

        return ApiResponse.success(result);
    }

    public ApiResponse<Map<String, Object>> getFlowTypeDistribution() {
        LocalDateTime sevenDaysAgo = LocalDate.now().atStartOfDay().minusDays(7);
        List<Object[]> typeCounts = operationLogRepository.countGroupByTypeSince(sevenDaysAgo);

        Map<String, Object> distribution = new LinkedHashMap<>();
        long total = 0;
        for (Object[] row : typeCounts) {
            PoolOperationLog.OperationType type = (PoolOperationLog.OperationType) row[0];
            long count = (long) row[1];
            distribution.put(type.name(), count);
            total += count;
        }
        distribution.put("total", total);

        return ApiResponse.success(distribution);
    }

    private long countUpcomingReturns() {
        List<Customer> managedCustomers = customerRepository.findByManagerIdNotNull();
        return managedCustomers.stream()
                .filter(c -> c.getUpdatedAt() != null
                        && java.time.Duration.between(c.getUpdatedAt(), LocalDateTime.now()).toDays() >= 25)
                .count();
    }

    private Map<String, Object> toFlowLogMap(PoolOperationLog log) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", log.getId());
        map.put("time", log.getCreatedAt() != null ? log.getCreatedAt().toString() : "");
        map.put("customerId", log.getCustomerId());
        String customerName = log.getCustomerName();
        if (customerName == null || customerName.isBlank()) {
            customerName = log.getCustomerNo();
        }
        if (customerName == null || customerName.isBlank()) {
            customerName = "客户" + log.getCustomerId();
        }
        map.put("customerName", customerName);
        map.put("operationType", log.getOperationType().name());
        map.put("operationTypeLabel", getOperationTypeName(log.getOperationType()));
        String operatorName = log.getOperatorName();
        if (operatorName == null || operatorName.isBlank()) {
            operatorName = log.getOperatorId();
        }
        if (operatorName == null || operatorName.isBlank()) {
            operatorName = getOperatorRole(log.getOperationType());
        }
        map.put("operatorName", operatorName);
        map.put("operatorRole", getOperatorRole(log.getOperationType()));
        map.put("detail", log.getRemark() != null ? log.getRemark() : "");
        String fromManager = log.getOriginalManagerName();
        if (fromManager == null || fromManager.isBlank()) {
            fromManager = log.getOriginalManagerId();
        }
        map.put("fromManager", fromManager != null ? fromManager : "公共池");
        String toManager = log.getTargetManagerName();
        if (toManager == null || toManager.isBlank()) {
            if (log.getOperationType() == PoolOperationLog.OperationType.CLAIM) {
                toManager = operatorName;
            } else {
                toManager = log.getTargetManagerId();
            }
        }
        map.put("toManager", toManager != null ? toManager : "公共池");
        return map;
    }

    private String getOperationTypeName(PoolOperationLog.OperationType type) {
        return switch (type) {
            case CLAIM -> "认领";
            case FORCE_RETURN -> "强制回收";
            case REASSIGN -> "改派";
            case AUTO_RETURN -> "自动退回";
            case PROTECTION_RELEASE -> "保护期释放";
            case RESIGN_RETURN -> "离职回收";
            case STATUS_CHANGE -> "状态变更";
        };
    }

    private String getOperatorRole(PoolOperationLog.OperationType type) {
        return switch (type) {
            case AUTO_RETURN, PROTECTION_RELEASE, RESIGN_RETURN -> "系统";
            default -> "操作员";
        };
    }
}
