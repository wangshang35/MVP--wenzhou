package com.wzhoubank.controller;

import com.wzhoubank.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "系统监控", description = "健康检查与统计")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "健康检查")
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.success(Map.of(
                "status", "UP",
                "timestamp", LocalDateTime.now(),
                "service", "wzhoubank-backend"
        ));
    }

    @GetMapping("/statistics")
    @Operation(summary = "统计概览")
    public ApiResponse<Map<String, Object>> statistics() {
        return ApiResponse.success(Map.of(
                "totalCustomers", 0,
                "totalVisits", 0,
                "totalTasks", 0,
                "activeUsers", 0
        ));
    }
}
