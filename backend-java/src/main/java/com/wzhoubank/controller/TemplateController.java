package com.wzhoubank.controller;

import com.wzhoubank.dto.request.FilingRecordCreateRequest;
import com.wzhoubank.dto.request.TemplateCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.TemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
@Tag(name = "模板管理", description = "表单模板与建档记录管理")
public class TemplateController {

    private final TemplateService templateService;

    @GetMapping
    @Operation(summary = "获取模板列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getTemplates(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String category) {
        return templateService.getTemplates(page, pageSize, category);
    }

    @GetMapping("/categories")
    @Operation(summary = "获取模板分类")
    public ApiResponse<List<String>> getCategories() {
        return templateService.getCategories();
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "按编码获取模板")
    public ApiResponse<Map<String, Object>> getTemplateByCode(@PathVariable String code) {
        return templateService.getTemplateByCode(code);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取模板详情")
    public ApiResponse<Map<String, Object>> getTemplateById(@PathVariable Long id) {
        return templateService.getTemplateById(id);
    }

    @PostMapping
    @Operation(summary = "创建模板")
    public ApiResponse<Map<String, Object>> createTemplate(@Valid @RequestBody TemplateCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return templateService.createTemplate(request, user.getUserId());
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新模板")
    public ApiResponse<Map<String, Object>> updateTemplate(@PathVariable Long id, @Valid @RequestBody TemplateCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return templateService.updateTemplate(id, request, user.getUserId());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除模板")
    public ApiResponse<Void> deleteTemplate(@PathVariable Long id) {
        return templateService.deleteTemplate(id);
    }

    @PutMapping("/{id}/publish")
    @Operation(summary = "发布模板")
    public ApiResponse<Map<String, Object>> publishTemplate(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return templateService.publishTemplate(id, body.get("changeLog"), user.getUserId());
    }

    @GetMapping("/{id}/versions")
    @Operation(summary = "获取模板版本列表")
    public ApiResponse<List<Map<String, Object>>> getTemplateVersions(@PathVariable Long id) {
        return templateService.getTemplateVersions(id);
    }

    @GetMapping("/{id}/versions/{version}")
    @Operation(summary = "获取指定版本")
    public ApiResponse<Map<String, Object>> getTemplateVersion(@PathVariable Long id, @PathVariable Integer version) {
        return templateService.getTemplateVersion(id, version);
    }

    @GetMapping("/records/filings")
    @Operation(summary = "获取建档记录列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getFilingRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String createdBy) {
        return templateService.getFilingRecords(page, pageSize, status, createdBy);
    }

    @PostMapping("/records/filings")
    @Operation(summary = "创建建档记录")
    public ApiResponse<Map<String, Object>> createFilingRecord(@RequestBody FilingRecordCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return templateService.createFilingRecord(request, user.getUserId());
    }

    @PutMapping("/records/filings/{id}")
    @Operation(summary = "更新建档记录")
    public ApiResponse<Map<String, Object>> updateFilingRecord(@PathVariable Long id, @RequestBody FilingRecordCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return templateService.updateFilingRecord(id, request, user.getUserId());
    }

    @PutMapping("/records/filings/{id}/submit")
    @Operation(summary = "提交建档记录")
    public ApiResponse<Map<String, Object>> submitFilingRecord(@PathVariable Long id, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return templateService.submitFilingRecord(id, user.getUserId());
    }
}
