package com.wzhoubank.service.impl;

import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.entity.Customer;
import com.wzhoubank.entity.PoolOperationLog;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.CustomerRepository;
import com.wzhoubank.repository.PoolOperationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PoolService {

    private final CustomerRepository customerRepository;
    private final PoolOperationLogRepository operationLogRepository;

    @Value("${pool.claim-protection-days:15}")
    private int claimProtectionDays;

    @Value("${pool.max-claim-count:50}")
    private int maxClaimCount;

    @Value("${pool.cooling-days:7}")
    private int coolingDays;

    public ApiResponse<PageResponse<Map<String, Object>>> getPublicPoolCustomers(int page, int pageSize, String keyword,
                                                                                  String industry, String region,
                                                                                  String returnReason, String status) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "poolEntryDate"));
        Page<Customer> customerPage;
        LocalDateTime now = LocalDateTime.now();

        if ("cooling".equalsIgnoreCase(status)) {
            customerPage = customerRepository.findCoolingCustomers(now, pageable);
        } else if ("available".equalsIgnoreCase(status)) {
            customerPage = customerRepository.findAvailableCustomers(now, pageable);
        } else if ("todayNew".equalsIgnoreCase(status)) {
            customerPage = customerRepository.findTodayNewInPool(now.toLocalDate().atStartOfDay(), pageable);
        } else if (keyword != null && !keyword.isEmpty()) {
            customerPage = customerRepository.searchPublicPoolByKeyword(keyword, pageable);
        } else if (industry != null && !industry.isEmpty()) {
            customerPage = customerRepository.findByManagerIdIsNullAndIndustry(industry, pageable);
        } else if (region != null && !region.isEmpty()) {
            customerPage = customerRepository.findByManagerIdIsNullAndAddressContaining(region, pageable);
        } else {
            customerPage = customerRepository.findByManagerIdIsNull(pageable);
        }

        List<Map<String, Object>> items = customerPage.getContent().stream()
                .map(this::toCustomerMapWithPoolInfo)
                .toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, customerPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<Map<String, Object>> getPublicPoolCustomerDetail(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("客户不存在: " + id));
        Map<String, Object> map = toCustomerMapWithPoolInfo(customer);

        List<PoolOperationLog> history = operationLogRepository.findByCustomerIdOrderByCreatedAtDesc(id);
        List<Map<String, Object>> historyMaps = history.stream().map(this::toOperationLogMap).toList();
        map.put("poolHistory", historyMaps);

        return ApiResponse.success(map);
    }

    @Transactional
    public ApiResponse<Map<String, Object>> claimCustomer(Long customerId, String currentUserId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("客户不存在: " + customerId));

        if (customer.getManagerId() != null && !customer.getManagerId().isEmpty()) {
            throw new BusinessException("该客户已被认领");
        }

        if (customer.getCoolingEndDate() != null && customer.getCoolingEndDate().isAfter(LocalDateTime.now())) {
            throw new BusinessException("该客户处于冷却期，不可认领，冷却期至 " + customer.getCoolingEndDate().toLocalDate());
        }

        long currentCount = customerRepository.countByManagerId(currentUserId);
        if (currentCount >= maxClaimCount) {
            throw new BusinessException("已达到最大客户数量限制: " + maxClaimCount);
        }

        LocalDateTime now = LocalDateTime.now();

        customer.setManagerId(currentUserId);
        customer.setUpdatedBy(currentUserId);
        customer.setUpdatedAt(now);
        customer.setProtectionEndDate(now.plusDays(claimProtectionDays));
        customer.setCoolingEndDate(null);
        customer.setPoolEntryDate(null);
        customer.setReturnReason(null);
        customer.setLastStatusUpdateDate(now);

        customer = customerRepository.save(customer);
        log.info("Customer claimed: {} by {}, protection until {}", customer.getCustomerNo(), currentUserId, customer.getProtectionEndDate());

        PoolOperationLog logEntry = new PoolOperationLog();
        logEntry.setCustomerId(customerId);
        logEntry.setCustomerNo(customer.getCustomerNo());
        logEntry.setCustomerName(customer.getCustomerName());
        logEntry.setOperationType(PoolOperationLog.OperationType.CLAIM);
        logEntry.setOperatorId(currentUserId);
        logEntry.setOperatorName(currentUserId);
        logEntry.setOriginalManagerId(null);
        logEntry.setTargetManagerId(currentUserId);
        logEntry.setTargetManagerName(currentUserId);
        logEntry.setRemark("客户认领，保护期至 " + customer.getProtectionEndDate().toLocalDate());
        operationLogRepository.save(logEntry);

        return ApiResponse.success(toCustomerMapWithPoolInfo(customer));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> batchClaimCustomers(List<Long> customerIds, String currentUserId, String remark) {
        long currentCount = customerRepository.countByManagerId(currentUserId);
        if (currentCount + customerIds.size() > maxClaimCount) {
            throw new BusinessException("认领后将达到 " + (currentCount + customerIds.size()) + " 个客户，超出上限 " + maxClaimCount);
        }

        List<Long> successIds = new ArrayList<>();
        List<Map<String, Object>> failList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Long customerId : customerIds) {
            try {
                Customer customer = customerRepository.findById(customerId).orElse(null);
                if (customer == null) {
                    failList.add(Map.of("customerId", customerId, "reason", "客户不存在"));
                    continue;
                }
                if (customer.getManagerId() != null && !customer.getManagerId().isEmpty()) {
                    failList.add(Map.of("customerId", customerId, "customerName", customer.getCustomerName(), "reason", "客户已被认领"));
                    continue;
                }
                if (customer.getCoolingEndDate() != null && customer.getCoolingEndDate().isAfter(now)) {
                    failList.add(Map.of("customerId", customerId, "customerName", customer.getCustomerName(), "reason", "客户处于冷却期"));
                    continue;
                }

                customer.setManagerId(currentUserId);
                customer.setUpdatedBy(currentUserId);
                customer.setUpdatedAt(now);
                customer.setProtectionEndDate(now.plusDays(claimProtectionDays));
                customer.setCoolingEndDate(null);
                customer.setPoolEntryDate(null);
                customer.setReturnReason(null);
                customer.setLastStatusUpdateDate(now);
                customerRepository.save(customer);
                successIds.add(customerId);

                PoolOperationLog logEntry = new PoolOperationLog();
                logEntry.setCustomerId(customerId);
                logEntry.setCustomerNo(customer.getCustomerNo());
                logEntry.setCustomerName(customer.getCustomerName());
                logEntry.setOperationType(PoolOperationLog.OperationType.CLAIM);
                logEntry.setOperatorId(currentUserId);
                logEntry.setOperatorName(currentUserId);
                logEntry.setOriginalManagerId(null);
                logEntry.setTargetManagerId(currentUserId);
                logEntry.setTargetManagerName(currentUserId);
                logEntry.setRemark(remark != null ? remark : "批量认领，保护期至 " + now.plusDays(claimProtectionDays).toLocalDate());
                operationLogRepository.save(logEntry);
            } catch (Exception e) {
                log.error("Failed to claim customer {}", customerId, e);
                failList.add(Map.of("customerId", customerId, "reason", "认领失败: " + e.getMessage()));
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successIds.size());
        result.put("successIds", successIds);
        result.put("failList", failList);

        log.info("Batch claim completed: {} success, {} failed", successIds.size(), failList.size());
        return ApiResponse.success(result);
    }

    public ApiResponse<PageResponse<Map<String, Object>>> getMyCustomers(int page, int pageSize, String keyword, String managerId) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<Customer> customerPage;

        if (keyword != null && !keyword.isEmpty()) {
            customerPage = customerRepository.searchByManagerIdAndKeyword(managerId, keyword, pageable);
        } else {
            customerPage = customerRepository.findByManagerId(managerId, pageable);
        }

        List<Map<String, Object>> items = customerPage.getContent().stream()
                .map(this::toCustomerMapWithPoolInfo)
                .toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, customerPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<Map<String, Object>> getPoolStatistics() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();

        long publicCount = customerRepository.countByManagerIdIsNull();
        long coolingCount = customerRepository.countCoolingInPublicPool(now);
        long availableCount = publicCount - coolingCount;
        long todayNewInPool = customerRepository.countTodayNewInPool(todayStart);
        long claimedToday = customerRepository.countClaimedToday(todayStart);

        Map<String, Object> stats = new HashMap<>();
        stats.put("publicPoolCount", publicCount);
        stats.put("availableCount", availableCount);
        stats.put("coolingCount", coolingCount);
        stats.put("todayNewInPool", todayNewInPool);
        stats.put("claimedToday", claimedToday);
        stats.put("totalCount", customerRepository.count());

        return ApiResponse.success(stats);
    }

    public ApiResponse<Map<String, Object>> getMyStatistics(String managerId) {
        LocalDateTime now = LocalDateTime.now();
        long myCount = customerRepository.countByManagerId(managerId);
        long protectedCount = customerRepository.countProtectedByManagerId(managerId, now);

        Map<String, Object> stats = new HashMap<>();
        stats.put("myClientCount", myCount);
        stats.put("claimLimit", maxClaimCount);
        stats.put("protectedCount", protectedCount);
        stats.put("claimProtectionDays", claimProtectionDays);

        return ApiResponse.success(stats);
    }

    @Transactional
    public ApiResponse<Void> forceReturnToPublicPool(Long customerId, String reason) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("客户不存在: " + customerId));

        String originalManagerId = customer.getManagerId();
        LocalDateTime now = LocalDateTime.now();

        customer.setManagerId(null);
        customer.setUpdatedBy("SYSTEM");
        customer.setUpdatedAt(now);
        customer.setPoolEntryDate(now);
        customer.setReturnReason(reason != null ? reason : "强制退回公共池");
        customer.setProtectionEndDate(null);
        customer.setCoolingEndDate(now.plusDays(coolingDays));
        customerRepository.save(customer);

        PoolOperationLog logEntry = new PoolOperationLog();
        logEntry.setCustomerId(customerId);
        logEntry.setCustomerNo(customer.getCustomerNo());
        logEntry.setCustomerName(customer.getCustomerName());
        logEntry.setOperationType(PoolOperationLog.OperationType.FORCE_RETURN);
        logEntry.setOperatorId("SYSTEM");
        logEntry.setOperatorName("系统");
        logEntry.setOriginalManagerId(originalManagerId);
        logEntry.setOriginalManagerName(originalManagerId);
        logEntry.setRemark(reason != null ? reason : "强制退回公共池，冷却期至 " + now.plusDays(coolingDays).toLocalDate());
        operationLogRepository.save(logEntry);

        log.info("Customer forced returned to public pool: {}, cooling until {}", customer.getCustomerNo(), customer.getCoolingEndDate());
        return ApiResponse.success();
    }

    @Transactional
    public ApiResponse<Void> reassignCustomer(Long customerId, String targetManagerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("客户不存在: " + customerId));

        String originalManagerId = customer.getManagerId();
        LocalDateTime now = LocalDateTime.now();

        customer.setManagerId(targetManagerId);
        customer.setUpdatedBy("SYSTEM");
        customer.setUpdatedAt(now);
        customer.setProtectionEndDate(now.plusDays(claimProtectionDays));
        customer.setPoolEntryDate(null);
        customer.setReturnReason(null);
        customer.setCoolingEndDate(null);
        customerRepository.save(customer);

        PoolOperationLog logEntry = new PoolOperationLog();
        logEntry.setCustomerId(customerId);
        logEntry.setCustomerNo(customer.getCustomerNo());
        logEntry.setCustomerName(customer.getCustomerName());
        logEntry.setOperationType(PoolOperationLog.OperationType.REASSIGN);
        logEntry.setOperatorId("SYSTEM");
        logEntry.setOperatorName("系统");
        logEntry.setOriginalManagerId(originalManagerId);
        logEntry.setOriginalManagerName(originalManagerId);
        logEntry.setTargetManagerId(targetManagerId);
        logEntry.setTargetManagerName(targetManagerId);
        logEntry.setRemark("手动改派，保护期至 " + now.plusDays(claimProtectionDays).toLocalDate());
        operationLogRepository.save(logEntry);

        log.info("Customer reassigned: {} from {} to {}", customer.getCustomerNo(), originalManagerId, targetManagerId);
        return ApiResponse.success();
    }

    public ApiResponse<List<Map<String, Object>>> getPoolHistory(Long customerId) {
        List<PoolOperationLog> logs = operationLogRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        List<Map<String, Object>> result = logs.stream()
                .map(this::toOperationLogMap)
                .toList();
        return ApiResponse.success(result);
    }

    private Map<String, Object> toCustomerMapWithPoolInfo(Customer customer) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", customer.getId());
        map.put("customerNo", customer.getCustomerNo());
        map.put("name", customer.getCustomerName());
        map.put("customerType", customer.getCustomerType() != null ? customer.getCustomerType().name() : null);
        map.put("industry", customer.getIndustry());
        map.put("address", customer.getAddress());
        map.put("contactName", customer.getContactName());
        map.put("contactPhone", customer.getContactPhone());
        map.put("contactPosition", customer.getContactPosition());
        map.put("managerId", customer.getManagerId());
        map.put("orgId", customer.getOrgId());
        map.put("status", customer.getStatus() != null ? customer.getStatus().name() : null);
        map.put("customerIntention", customer.getCustomerIntention() != null ? customer.getCustomerIntention().name() : null);
        map.put("inPool", customer.getManagerId() == null || customer.getManagerId().isEmpty());

        LocalDateTime now = LocalDateTime.now();

        map.put("poolEntryDate", customer.getPoolEntryDate());
        map.put("returnReason", customer.getReturnReason());
        map.put("protectionEndDate", customer.getProtectionEndDate());
        map.put("coolingEndDate", customer.getCoolingEndDate());
        map.put("lastVisitDate", customer.getLastVisitDate());
        map.put("lastStatusUpdateDate", customer.getLastStatusUpdateDate());

        boolean isCooling = customer.getCoolingEndDate() != null && customer.getCoolingEndDate().isAfter(now);
        boolean isProtected = customer.getProtectionEndDate() != null && customer.getProtectionEndDate().isAfter(now);
        map.put("isCooling", isCooling);
        map.put("isProtected", isProtected);

        map.put("createdAt", customer.getCreatedAt());
        map.put("updatedAt", customer.getUpdatedAt());
        return map;
    }

    private Map<String, Object> toOperationLogMap(PoolOperationLog logEntry) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", logEntry.getId());
        map.put("customerId", logEntry.getCustomerId());
        map.put("customerNo", logEntry.getCustomerNo());
        map.put("customerName", logEntry.getCustomerName());
        map.put("operationType", logEntry.getOperationType().name());
        map.put("operationTypeName", getOperationTypeName(logEntry.getOperationType()));
        map.put("operatorId", logEntry.getOperatorId());
        map.put("operatorName", logEntry.getOperatorName());
        map.put("originalManagerId", logEntry.getOriginalManagerId());
        map.put("originalManagerName", logEntry.getOriginalManagerName());
        map.put("targetManagerId", logEntry.getTargetManagerId());
        map.put("targetManagerName", logEntry.getTargetManagerName());
        map.put("remark", logEntry.getRemark());
        map.put("createdAt", logEntry.getCreatedAt());
        return map;
    }

    private String getOperationTypeName(PoolOperationLog.OperationType type) {
        return switch (type) {
            case CLAIM -> "认领";
            case FORCE_RETURN -> "强制退回";
            case REASSIGN -> "改派";
            case AUTO_RETURN -> "自动退回";
            case PROTECTION_RELEASE -> "保护期释放";
            case RESIGN_RETURN -> "离职回收";
            case STATUS_CHANGE -> "状态变更";
        };
    }
}
