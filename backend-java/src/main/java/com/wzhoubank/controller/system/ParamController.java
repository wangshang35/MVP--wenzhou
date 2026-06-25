package com.wzhoubank.controller.system;

import com.wzhoubank.dto.request.ParameterCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.ParameterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/parameters")
@RequiredArgsConstructor
@Tag(name = "参数管理", description = "系统参数CRUD操作")
public class ParamController {

    private final ParameterService parameterService;

    @GetMapping("/categories")
    @Operation(summary = "获取参数分类")
    public ApiResponse<List<Map<String, Object>>> getParamCategories() {
        return parameterService.getParamCategories();
    }

    @PostMapping("/categories")
    @Operation(summary = "创建参数分类")
    public ApiResponse<Map<String, Object>> createParamCategory(@RequestBody Map<String, String> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return parameterService.createParamCategory(body.get("categoryCode"), body.get("categoryName"), body.get("description"), user.getUserId());
    }

    @GetMapping
    @Operation(summary = "获取参数列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getParameters(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String category) {
        return parameterService.getParameters(page, pageSize, category);
    }

    @GetMapping("/{paramCode}")
    @Operation(summary = "获取参数详情")
    public ApiResponse<Map<String, Object>> getParameterByCode(@PathVariable String paramCode) {
        return parameterService.getParameterByCode(paramCode);
    }

    @PostMapping
    @Operation(summary = "创建参数")
    public ApiResponse<Map<String, Object>> createParameter(@RequestBody ParameterCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return parameterService.createParameter(request, user.getUserId());
    }

    @PutMapping("/{paramCode}")
    @Operation(summary = "更新参数")
    public ApiResponse<Map<String, Object>> updateParameter(@PathVariable String paramCode, @RequestBody ParameterCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return parameterService.updateParameter(paramCode, request, user.getUserId());
    }

    @DeleteMapping("/{paramCode}")
    @Operation(summary = "删除参数")
    public ApiResponse<Void> deleteParameter(@PathVariable String paramCode, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return parameterService.deleteParameter(paramCode, user.getUserId());
    }

    @GetMapping("/{paramCode}/history")
    @Operation(summary = "获取参数变更历史")
    public ApiResponse<List<Map<String, Object>>> getParameterHistory(@PathVariable String paramCode) {
        return parameterService.getParameterHistory(paramCode);
    }

    @PostMapping("/{paramCode}/rollback")
    @Operation(summary = "回滚参数版本")
    public ApiResponse<Void> rollbackParameter(@PathVariable String paramCode, @RequestBody Map<String, Integer> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return parameterService.rollbackParameter(paramCode, body.get("version"), user.getUserId());
    }
}
