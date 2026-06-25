package com.wzhoubank.controller;

import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.PoolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pool")
@RequiredArgsConstructor
@Tag(name = "客户池管理", description = "客户池操作接口")
public class PoolController {

    private final PoolService poolService;

    @GetMapping("/public")
    @Operation(summary = "获取公共池客户列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getPublicPoolCustomers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String returnReason,
            @RequestParam(required = false) String status) {
        return poolService.getPublicPoolCustomers(page, pageSize, keyword, industry, region, returnReason, status);
    }

    @GetMapping("/public/{id}")
    @Operation(summary = "获取公共池客户详情")
    public ApiResponse<Map<String, Object>> getPublicPoolCustomerDetail(@PathVariable Long id) {
        return poolService.getPublicPoolCustomerDetail(id);
    }

    @PostMapping("/claim/{customerId}")
    @Operation(summary = "认领单个客户")
    public ApiResponse<Map<String, Object>> claimCustomer(@PathVariable Long customerId, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return poolService.claimCustomer(customerId, user.getUserId());
    }

    @PostMapping("/claim/batch")
    @Operation(summary = "批量认领客户")
    public ApiResponse<Map<String, Object>> batchClaimCustomers(@RequestBody Map<String, Object> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        @SuppressWarnings("unchecked")
        List<Long> customerIds = ((List<Number>) body.get("customerIds")).stream()
                .map(Number::longValue)
                .toList();
        String remark = (String) body.get("remark");
        return poolService.batchClaimCustomers(customerIds, user.getUserId(), remark);
    }

    @GetMapping("/my")
    @Operation(summary = "获取我名下的客户")
    public ApiResponse<PageResponse<Map<String, Object>>> getMyCustomers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword,
            Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return poolService.getMyCustomers(page, pageSize, keyword, user.getUserId());
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取池统计数据")
    public ApiResponse<Map<String, Object>> getPoolStatistics() {
        return poolService.getPoolStatistics();
    }

    @GetMapping("/my/statistics")
    @Operation(summary = "获取我的客户统计")
    public ApiResponse<Map<String, Object>> getMyStatistics(Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return poolService.getMyStatistics(user.getUserId());
    }

    @PostMapping("/return/{customerId}")
    @Operation(summary = "强制退回客户到公共池")
    public ApiResponse<Void> forceReturnToPublicPool(@PathVariable Long customerId, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return poolService.forceReturnToPublicPool(customerId, reason);
    }

    @PostMapping("/reassign")
    @Operation(summary = "手动改派客户")
    public ApiResponse<Void> reassignCustomer(@RequestBody Map<String, Object> body) {
        Long customerId = ((Number) body.get("customerId")).longValue();
        String targetManagerId = (String) body.get("targetManagerId");
        return poolService.reassignCustomer(customerId, targetManagerId);
    }

    @GetMapping("/history/{customerId}")
    @Operation(summary = "获取客户池操作历史")
    public ApiResponse<List<Map<String, Object>>> getPoolHistory(@PathVariable Long customerId) {
        return poolService.getPoolHistory(customerId);
    }
}
