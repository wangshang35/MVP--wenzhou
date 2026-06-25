package com.wzhoubank.controller;

import com.wzhoubank.dto.request.TaskCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "任务管理", description = "任务CRUD操作")
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    @Operation(summary = "获取任务列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getTasks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String assigneeId) {
        return taskService.getTasks(page, pageSize, status, assigneeId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取任务详情")
    public ApiResponse<Map<String, Object>> getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    @PostMapping
    @Operation(summary = "创建任务")
    public ApiResponse<Map<String, Object>> createTask(@Valid @RequestBody TaskCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return taskService.createTask(request, user.getUserId());
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新任务")
    public ApiResponse<Map<String, Object>> updateTask(@PathVariable Long id, @Valid @RequestBody TaskCreateRequest request) {
        return taskService.updateTask(id, request);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新任务状态")
    public ApiResponse<Map<String, Object>> updateTaskStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return taskService.updateTaskStatus(id, body.get("status"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除任务")
    public ApiResponse<Void> deleteTask(@PathVariable Long id) {
        return taskService.deleteTask(id);
    }
}
