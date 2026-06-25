package com.wzhoubank.controller;

import com.wzhoubank.dto.request.CustomerCreateRequest;
import com.wzhoubank.dto.request.CustomerImportRequest;
import com.wzhoubank.dto.request.CustomerProfileRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.CustomerImportResult;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "客户管理", description = "客户CRUD及关联操作")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @Operation(summary = "获取客户列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getCustomers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String customerType,
            @RequestParam(required = false) String managerId) {
        return customerService.getCustomers(page, pageSize, keyword, customerType, managerId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取客户详情")
    public ApiResponse<Map<String, Object>> getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    @PostMapping
    @Operation(summary = "创建客户")
    public ApiResponse<Map<String, Object>> createCustomer(@Valid @RequestBody CustomerCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return customerService.createCustomer(request, user.getUserId());
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新客户")
    public ApiResponse<Map<String, Object>> updateCustomer(@PathVariable Long id, @Valid @RequestBody CustomerCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return customerService.updateCustomer(id, request, user.getUserId());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除客户")
    public ApiResponse<Void> deleteCustomer(@PathVariable Long id) {
        return customerService.deleteCustomer(id);
    }

    @GetMapping("/{id}/products")
    @Operation(summary = "获取客户产品")
    public ApiResponse<List<Map<String, Object>>> getCustomerProducts(@PathVariable Long id) {
        return customerService.getCustomerProducts(id);
    }

    @GetMapping("/{id}/tags")
    @Operation(summary = "获取客户标签")
    public ApiResponse<List<Map<String, Object>>> getCustomerTags(@PathVariable Long id) {
        return customerService.getCustomerTags(id);
    }

    @PostMapping("/{id}/tags")
    @Operation(summary = "添加客户标签")
    public ApiResponse<Map<String, Object>> addCustomerTag(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return customerService.addCustomerTag(id, body.get("tagName"), body.get("tagColor"), user.getUserId());
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    @Operation(summary = "删除客户标签")
    public ApiResponse<Void> removeCustomerTag(@PathVariable Long id, @PathVariable Long tagId) {
        return customerService.removeCustomerTag(id, tagId);
    }

    @GetMapping("/{id}/relations")
    @Operation(summary = "获取客户关联关系")
    public ApiResponse<List<Map<String, Object>>> getCustomerRelations(@PathVariable Long id) {
        return customerService.getCustomerRelations(id);
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入客户")
    public ApiResponse<CustomerImportResult> importCustomers(@Valid @RequestBody CustomerImportRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return customerService.importCustomers(request, user.getUserId());
    }

    @GetMapping("/nearby")
    @Operation(summary = "获取周边客户列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getNearbyCustomers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder) {
        return customerService.getNearbyCustomers(page, pageSize, keyword, industry, region, sortBy, sortOrder);
    }

    @GetMapping("/industries")
    @Operation(summary = "获取行业列表")
    public ApiResponse<List<String>> getIndustries() {
        return customerService.getIndustries();
    }

    @GetMapping("/identify")
    @Operation(summary = "客户智能辨识")
    public ApiResponse<Map<String, Object>> identifyCustomer(@RequestParam String keyword) {
        return customerService.identifyCustomer(keyword);
    }

    @GetMapping("/{id}/profile")
    @Operation(summary = "获取客户360视图聚合数据")
    public ApiResponse<Map<String, Object>> getCustomerProfile(@PathVariable Long id) {
        return customerService.getCustomerProfile(id);
    }

    @GetMapping("/{id}/visits")
    @Operation(summary = "获取客户拜访记录列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getCustomerVisits(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String visitType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return customerService.getCustomerVisits(id, page, pageSize, status, visitType, startDate, endDate);
    }

    @PostMapping("/profile")
    @Operation(summary = "轻量建档")
    public ApiResponse<Map<String, Object>> createProfile(@Valid @RequestBody CustomerProfileRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return customerService.createProfile(request, user.getUserId());
    }
}
