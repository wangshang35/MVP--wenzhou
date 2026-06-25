package com.wzhoubank.controller;

import com.wzhoubank.dto.request.VisitCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.service.impl.VisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/visits")
@RequiredArgsConstructor
@Tag(name = "拜访管理", description = "拜访记录CRUD操作")
public class VisitController {

    private final VisitService visitService;

    @GetMapping
    @Operation(summary = "获取拜访列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getVisits(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String managerId,
            @RequestParam(required = false) Long customerId) {
        return visitService.getVisits(page, pageSize, managerId, customerId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取拜访详情")
    public ApiResponse<Map<String, Object>> getVisitById(@PathVariable Long id) {
        return visitService.getVisitById(id);
    }

    @PostMapping
    @Operation(summary = "创建拜访记录")
    public ApiResponse<Map<String, Object>> createVisit(@Valid @RequestBody VisitCreateRequest request) {
        return visitService.createVisit(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新拜访记录")
    public ApiResponse<Map<String, Object>> updateVisit(@PathVariable Long id, @Valid @RequestBody VisitCreateRequest request) {
        return visitService.updateVisit(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除拜访记录")
    public ApiResponse<Void> deleteVisit(@PathVariable Long id) {
        return visitService.deleteVisit(id);
    }
}
