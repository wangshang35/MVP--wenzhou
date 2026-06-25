package com.wzhoubank.service.impl;

import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.entity.Customer;
import com.wzhoubank.entity.PoolOperationLog;
import com.wzhoubank.entity.PoolReturnRule;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.CustomerRepository;
import com.wzhoubank.repository.PoolOperationLogRepository;
import com.wzhoubank.repository.PoolReturnRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PoolReturnRuleService {

    private final PoolReturnRuleRepository ruleRepository;
    private final CustomerRepository customerRepository;
    private final PoolOperationLogRepository operationLogRepository;

    public ApiResponse<List<Map<String, Object>>> getAllRules() {
        List<PoolReturnRule> rules = ruleRepository.findAllByOrderByPriorityAsc();
        List<Map<String, Object>> result = rules.stream()
                .map(this::toRuleMap)
                .collect(Collectors.toList());
        return ApiResponse.success(result);
    }

    public ApiResponse<List<Map<String, Object>>> getEnabledRules() {
        List<PoolReturnRule> rules = ruleRepository.findByEnabledTrueOrderByPriorityAsc();
        List<Map<String, Object>> result = rules.stream()
                .map(this::toRuleMap)
                .collect(Collectors.toList());
        return ApiResponse.success(result);
    }

    public ApiResponse<Map<String, Object>> getRuleById(Long id) {
        PoolReturnRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("规则不存在: " + id));
        return ApiResponse.success(toRuleMap(rule));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createRule(Map<String, Object> body) {
        String ruleCode = (String) body.get("ruleCode");
        if (ruleRepository.existsByRuleCode(ruleCode)) {
            throw new BusinessException("规则编码已存在: " + ruleCode);
        }

        PoolReturnRule rule = new PoolReturnRule();
        setRuleFields(rule, body);
        rule.setRuleCode(ruleCode);

        Integer maxPriority = ruleRepository.findAllByOrderByPriorityAsc().stream()
                .map(PoolReturnRule::getPriority)
                .max(Integer::compareTo)
                .orElse(0);
        rule.setPriority(body.get("priority") != null ? ((Number) body.get("priority")).intValue() : maxPriority + 1);

        rule = ruleRepository.save(rule);
        log.info("Return rule created: {} - {}", rule.getRuleCode(), rule.getRuleName());
        return ApiResponse.success(toRuleMap(rule));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateRule(Long id, Map<String, Object> body) {
        PoolReturnRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("规则不存在: " + id));

        setRuleFields(rule, body);

        if (body.get("priority") != null) {
            rule.setPriority(((Number) body.get("priority")).intValue());
        }

        rule = ruleRepository.save(rule);
        log.info("Return rule updated: {} - {}", rule.getRuleCode(), rule.getRuleName());
        return ApiResponse.success(toRuleMap(rule));
    }

    @Transactional
    public ApiResponse<Void> deleteRule(Long id) {
        PoolReturnRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("规则不存在: " + id));
        ruleRepository.delete(rule);
        log.info("Return rule deleted: {} - {}", rule.getRuleCode(), rule.getRuleName());
        return ApiResponse.success();
    }

    @Transactional
    public ApiResponse<Void> toggleRuleEnabled(Long id) {
        PoolReturnRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("规则不存在: " + id));
        rule.setEnabled(!rule.getEnabled());
        ruleRepository.save(rule);
        log.info("Return rule toggled: {} enabled={}", rule.getRuleCode(), rule.getEnabled());
        return ApiResponse.success();
    }

    @Transactional
    public ApiResponse<Void> reorderRules(List<Map<String, Object>> orderList) {
        for (Map<String, Object> item : orderList) {
            Long ruleId = ((Number) item.get("id")).longValue();
            Integer priority = ((Number) item.get("priority")).intValue();
            ruleRepository.findById(ruleId).ifPresent(rule -> {
                rule.setPriority(priority);
                ruleRepository.save(rule);
            });
        }
        log.info("Return rules reordered");
        return ApiResponse.success();
    }

    @Transactional
    public ApiResponse<Map<String, Object>> executeRules() {
        List<PoolReturnRule> enabledRules = ruleRepository.findByEnabledTrueOrderByPriorityAsc();
        if (enabledRules.isEmpty()) {
            return ApiResponse.success(Map.of("returnedCount", 0, "warningCount", 0, "details", List.of()));
        }

        List<Customer> allManagedCustomers = customerRepository.findByManagerIdNotNull();
        List<Map<String, Object>> returnedList = new ArrayList<>();
        List<Map<String, Object>> warningList = new ArrayList<>();
        int returnedCount = 0;
        int warningCount = 0;

        for (Customer customer : allManagedCustomers) {
            for (PoolReturnRule rule : enabledRules) {
                RuleEvaluationResult result = evaluateRule(customer, rule);
                if (result.shouldReturn) {
                    String originalManagerId = customer.getManagerId();
                    customer.setManagerId(null);
                    customer.setUpdatedBy("SYSTEM");
                    customer.setUpdatedAt(LocalDateTime.now());
                    customerRepository.save(customer);

                    PoolOperationLog logEntry = new PoolOperationLog();
                    logEntry.setCustomerId(customer.getId());
                    logEntry.setCustomerNo(customer.getCustomerNo());
                    logEntry.setOperationType(PoolOperationLog.OperationType.AUTO_RETURN);
                    logEntry.setOperatorId("SYSTEM");
                    logEntry.setOriginalManagerId(originalManagerId);
                    logEntry.setRemark("规则\"" + rule.getRuleName() + "\"触发自动退回: " + result.reason);
                    operationLogRepository.save(logEntry);

                    returnedList.add(Map.of(
                            "customerId", customer.getId(),
                            "customerName", customer.getCustomerName(),
                            "ruleName", rule.getRuleName(),
                            "reason", result.reason
                    ));
                    returnedCount++;
                    break;
                } else if (result.shouldWarn) {
                    warningList.add(Map.of(
                            "customerId", customer.getId(),
                            "customerName", customer.getCustomerName(),
                            "ruleName", rule.getRuleName(),
                            "reason", result.reason
                    ));
                    warningCount++;
                }
            }
        }

        log.info("Rule execution completed: {} returned, {} warning", returnedCount, warningCount);
        Map<String, Object> result = new HashMap<>();
        result.put("returnedCount", returnedCount);
        result.put("warningCount", warningCount);
        result.put("returnedList", returnedList);
        result.put("warningList", warningList);
        return ApiResponse.success(result);
    }

    public ApiResponse<Map<String, Object>> getRuleStatistics() {
        long totalRules = ruleRepository.count();
        long enabledRules = ruleRepository.countByEnabledTrue();
        long publicPoolCount = customerRepository.countByManagerIdIsNull();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRules", totalRules);
        stats.put("enabledRules", enabledRules);
        stats.put("disabledRules", totalRules - enabledRules);
        stats.put("publicPoolCount", publicPoolCount);
        return ApiResponse.success(stats);
    }

    private RuleEvaluationResult evaluateRule(Customer customer, PoolReturnRule rule) {
        LocalDateTime now = LocalDateTime.now();

        switch (rule.getConditionType()) {
            case NO_VISIT: {
                if (customer.getUpdatedAt() == null) return new RuleEvaluationResult(false, false, "");
                long daysSinceUpdate = java.time.Duration.between(customer.getUpdatedAt(), now).toDays();
                int threshold = rule.getConditionValue();

                if (daysSinceUpdate >= threshold) {
                    return new RuleEvaluationResult(true, false, "连续" + daysSinceUpdate + "天无有效拜访（阈值" + threshold + "天）");
                }
                if (rule.getWarningDays() != null && daysSinceUpdate >= threshold - rule.getWarningDays()) {
                    return new RuleEvaluationResult(false, true, "即将达到无拜访阈值（剩余" + (threshold - daysSinceUpdate) + "天）");
                }
                break;
            }
            case NO_STATUS_UPDATE: {
                if (customer.getUpdatedAt() == null) return new RuleEvaluationResult(false, false, "");
                long daysSinceUpdate = java.time.Duration.between(customer.getUpdatedAt(), now).toDays();
                int threshold = rule.getConditionValue();

                if (daysSinceUpdate >= threshold) {
                    return new RuleEvaluationResult(true, false, "连续" + daysSinceUpdate + "天无状态更新（阈值" + threshold + "天）");
                }
                if (rule.getWarningDays() != null && daysSinceUpdate >= threshold - rule.getWarningDays()) {
                    return new RuleEvaluationResult(false, true, "即将达到无状态更新阈值（剩余" + (threshold - daysSinceUpdate) + "天）");
                }
                break;
            }
            case INTENTION_LOST: {
                if (customer.getStatus() == Customer.CustomerStatus.inactive) {
                    return new RuleEvaluationResult(true, false, "客户状态为已流失");
                }
                break;
            }
            case PROTECTION_EXPIRED: {
                if (customer.getUpdatedAt() != null && rule.getProtectionDays() != null) {
                    long daysSinceClaim = java.time.Duration.between(customer.getUpdatedAt(), now).toDays();
                    int maxDays = rule.getProtectionMaxDays() != null ? rule.getProtectionMaxDays() : rule.getProtectionDays();
                    if (daysSinceClaim > maxDays) {
                        return new RuleEvaluationResult(true, false, "保护期已超期" + daysSinceClaim + "天（上限" + maxDays + "天）");
                    }
                }
                break;
            }
            case COMPOUND: {
                if (customer.getUpdatedAt() == null) return new RuleEvaluationResult(false, false, "");
                long daysSinceUpdate = java.time.Duration.between(customer.getUpdatedAt(), now).toDays();
                int threshold = rule.getConditionValue();
                boolean noVisitMet = daysSinceUpdate >= threshold;

                boolean noStatusMet = noVisitMet;

                if (rule.getLogicOperator() == PoolReturnRule.LogicOperator.AND) {
                    if (noVisitMet && noStatusMet) {
                        return new RuleEvaluationResult(true, false, "复合条件(AND)满足: " + daysSinceUpdate + "天无拜访且无状态更新");
                    }
                } else {
                    if (noVisitMet || noStatusMet) {
                        return new RuleEvaluationResult(true, false, "复合条件(OR)满足: " + daysSinceUpdate + "天无拜访或无状态更新");
                    }
                }

                if (rule.getWarningDays() != null && daysSinceUpdate >= threshold - rule.getWarningDays()) {
                    return new RuleEvaluationResult(false, true, "即将达到复合条件阈值（剩余" + (threshold - daysSinceUpdate) + "天）");
                }
                break;
            }
        }

        return new RuleEvaluationResult(false, false, "");
    }

    private void setRuleFields(PoolReturnRule rule, Map<String, Object> body) {
        if (body.get("ruleName") != null) rule.setRuleName((String) body.get("ruleName"));
        if (body.get("conditionType") != null) rule.setConditionType(PoolReturnRule.ConditionType.valueOf((String) body.get("conditionType")));
        if (body.get("conditionOperator") != null) rule.setConditionOperator((String) body.get("conditionOperator"));
        if (body.get("conditionValue") != null) rule.setConditionValue(((Number) body.get("conditionValue")).intValue());
        if (body.get("logicOperator") != null) rule.setLogicOperator(PoolReturnRule.LogicOperator.valueOf((String) body.get("logicOperator")));
        if (body.get("enabled") != null) rule.setEnabled((Boolean) body.get("enabled"));
        if (body.get("warningDays") != null) rule.setWarningDays(((Number) body.get("warningDays")).intValue());
        if (body.get("warningInApp") != null) rule.setWarningInApp((Boolean) body.get("warningInApp"));
        if (body.get("warningSms") != null) rule.setWarningSms((Boolean) body.get("warningSms"));
        if (body.get("warningRemedial") != null) rule.setWarningRemedial((Boolean) body.get("warningRemedial"));
        if (body.get("exemptStrongIntention") != null) rule.setExemptStrongIntention((Boolean) body.get("exemptStrongIntention"));
        if (body.get("accelerateForNoneIntention") != null) rule.setAccelerateForNoneIntention((Boolean) body.get("accelerateForNoneIntention"));
        if (body.get("accelerateDays") != null) rule.setAccelerateDays(((Number) body.get("accelerateDays")).intValue());
        if (body.get("immediateForLost") != null) rule.setImmediateForLost((Boolean) body.get("immediateForLost"));
        if (body.get("protectionDays") != null) rule.setProtectionDays(((Number) body.get("protectionDays")).intValue());
        if (body.get("protectionExtensionDays") != null) rule.setProtectionExtensionDays(((Number) body.get("protectionExtensionDays")).intValue());
        if (body.get("strongIntentionExtensionDays") != null) rule.setStrongIntentionExtensionDays(((Number) body.get("strongIntentionExtensionDays")).intValue());
        if (body.get("protectionMaxDays") != null) rule.setProtectionMaxDays(((Number) body.get("protectionMaxDays")).intValue());
        if (body.get("coolingDays") != null) rule.setCoolingDays(((Number) body.get("coolingDays")).intValue());
        if (body.get("description") != null) rule.setDescription((String) body.get("description"));
    }

    private Map<String, Object> toRuleMap(PoolReturnRule rule) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", rule.getId());
        map.put("ruleName", rule.getRuleName());
        map.put("ruleCode", rule.getRuleCode());
        map.put("conditionType", rule.getConditionType().name());
        map.put("conditionOperator", rule.getConditionOperator());
        map.put("conditionValue", rule.getConditionValue());
        map.put("logicOperator", rule.getLogicOperator() != null ? rule.getLogicOperator().name() : null);
        map.put("priority", rule.getPriority());
        map.put("enabled", rule.getEnabled());
        map.put("warningDays", rule.getWarningDays());
        map.put("warningInApp", rule.getWarningInApp());
        map.put("warningSms", rule.getWarningSms());
        map.put("warningRemedial", rule.getWarningRemedial());
        map.put("exemptStrongIntention", rule.getExemptStrongIntention());
        map.put("accelerateForNoneIntention", rule.getAccelerateForNoneIntention());
        map.put("accelerateDays", rule.getAccelerateDays());
        map.put("immediateForLost", rule.getImmediateForLost());
        map.put("protectionDays", rule.getProtectionDays());
        map.put("protectionExtensionDays", rule.getProtectionExtensionDays());
        map.put("strongIntentionExtensionDays", rule.getStrongIntentionExtensionDays());
        map.put("protectionMaxDays", rule.getProtectionMaxDays());
        map.put("coolingDays", rule.getCoolingDays());
        map.put("description", rule.getDescription());
        map.put("createdAt", rule.getCreatedAt());
        map.put("updatedAt", rule.getUpdatedAt());
        return map;
    }

    private record RuleEvaluationResult(boolean shouldReturn, boolean shouldWarn, String reason) {}
}
