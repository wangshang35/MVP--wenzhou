package com.wzhoubank.controller.system;

import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.service.impl.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/system/logs")
@RequiredArgsConstructor
@Tag(name = "日志管理", description = "操作日志查询")
public class LogController {

    private final LogService logService;

    @GetMapping
    @Operation(summary = "获取日志列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String operationModule,
            @RequestParam(required = false) String operationStatus,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return logService.getLogs(page, pageSize, userId, operationType, operationModule, operationStatus, startDate, endDate);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取日志统计")
    public ApiResponse<Map<String, Object>> getLogStatistics() {
        return logService.getLogStatistics();
    }

    @GetMapping("/errors")
    @Operation(summary = "获取错误日志")
    public ApiResponse<PageResponse<Map<String, Object>>> getErrorLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return logService.getErrorLogs(page, pageSize);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户日志")
    public ApiResponse<PageResponse<Map<String, Object>>> getUserLogs(
            @PathVariable String userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return logService.getUserLogs(userId, page, pageSize);
    }
}
