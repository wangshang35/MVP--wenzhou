package com.wzhoubank.controller;

import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.PoolReturnRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pool/rules")
@RequiredArgsConstructor
@Tag(name = "退回规则配置", description = "客户池退回规则管理接口")
public class PoolReturnRuleController {

    private final PoolReturnRuleService ruleService;

    @GetMapping
    @Operation(summary = "获取所有规则列表")
    public ApiResponse<List<Map<String, Object>>> getAllRules() {
        return ruleService.getAllRules();
    }

    @GetMapping("/enabled")
    @Operation(summary = "获取已启用的规则列表")
    public ApiResponse<List<Map<String, Object>>> getEnabledRules() {
        return ruleService.getEnabledRules();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取规则详情")
    public ApiResponse<Map<String, Object>> getRuleById(@PathVariable Long id) {
        return ruleService.getRuleById(id);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取规则统计")
    public ApiResponse<Map<String, Object>> getRuleStatistics() {
        return ruleService.getRuleStatistics();
    }

    @PostMapping
    @Operation(summary = "创建退回规则")
    public ApiResponse<Map<String, Object>> createRule(@RequestBody Map<String, Object> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        body.put("createdBy", user.getUserId());
        return ruleService.createRule(body);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新退回规则")
    public ApiResponse<Map<String, Object>> updateRule(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        body.put("updatedBy", user.getUserId());
        return ruleService.updateRule(id, body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除退回规则")
    public ApiResponse<Void> deleteRule(@PathVariable Long id) {
        return ruleService.deleteRule(id);
    }

    @PostMapping("/{id}/toggle")
    @Operation(summary = "切换规则启用/禁用状态")
    public ApiResponse<Void> toggleRuleEnabled(@PathVariable Long id) {
        return ruleService.toggleRuleEnabled(id);
    }

    @PutMapping("/reorder")
    @Operation(summary = "规则优先级排序")
    public ApiResponse<Void> reorderRules(@RequestBody List<Map<String, Object>> orderList) {
        return ruleService.reorderRules(orderList);
    }

    @PostMapping("/execute")
    @Operation(summary = "手动执行规则引擎")
    public ApiResponse<Map<String, Object>> executeRules() {
        return ruleService.executeRules();
    }
}
