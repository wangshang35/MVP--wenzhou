package com.wzhoubank.controller;

import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.service.impl.PoolMonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pool/monitor")
@RequiredArgsConstructor
@Tag(name = "池流转监控", description = "客户池流转监控接口")
public class PoolMonitorController {

    private final PoolMonitorService monitorService;

    @GetMapping("/overview")
    @Operation(summary = "获取监控概览数据")
    public ApiResponse<Map<String, Object>> getMonitorOverview() {
        return monitorService.getMonitorOverview();
    }

    @GetMapping("/flow-logs")
    @Operation(summary = "获取流转日志列表")
    public ApiResponse<List<Map<String, Object>>> getRecentFlowLogs(
            @RequestParam(defaultValue = "7") int days) {
        return monitorService.getRecentFlowLogs(days);
    }

    @GetMapping("/flow-logs/{operationType}")
    @Operation(summary = "按类型获取流转日志")
    public ApiResponse<List<Map<String, Object>>> getFlowLogsByType(
            @PathVariable String operationType) {
        return monitorService.getFlowLogsByType(operationType);
    }

    @GetMapping("/flow-trend")
    @Operation(summary = "获取流转趋势数据")
    public ApiResponse<Map<String, Object>> getFlowTrend(
            @RequestParam(defaultValue = "7") int days) {
        return monitorService.getFlowTrend(days);
    }

    @GetMapping("/manager-distribution")
    @Operation(summary = "获取客户经理客户分布")
    public ApiResponse<List<Map<String, Object>>> getManagerDistribution() {
        return monitorService.getManagerDistribution();
    }

    @GetMapping("/upcoming-returns")
    @Operation(summary = "获取即将退回的客户列表")
    public ApiResponse<List<Map<String, Object>>> getUpcomingReturns() {
        return monitorService.getUpcomingReturns();
    }

    @GetMapping("/flow-type-distribution")
    @Operation(summary = "获取流转类型分布")
    public ApiResponse<Map<String, Object>> getFlowTypeDistribution() {
        return monitorService.getFlowTypeDistribution();
    }
}
