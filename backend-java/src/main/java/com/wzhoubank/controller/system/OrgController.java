package com.wzhoubank.controller.system;

import com.wzhoubank.dto.request.OrgCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.OrgService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/orgs")
@RequiredArgsConstructor
@Tag(name = "组织管理", description = "系统组织CRUD操作")
public class OrgController {

    private final OrgService orgService;

    @GetMapping
    @Operation(summary = "获取组织列表")
    public ApiResponse<List<Map<String, Object>>> getOrgs() {
        return orgService.getOrgs();
    }

    @GetMapping("/tree")
    @Operation(summary = "获取组织树")
    public ApiResponse<List<Map<String, Object>>> getOrgTree() {
        return orgService.getOrgTree();
    }

    @GetMapping("/types")
    @Operation(summary = "获取组织类型")
    public ApiResponse<List<Map<String, Object>>> getOrgTypes() {
        return orgService.getOrgTypes();
    }

    @GetMapping("/{orgId}")
    @Operation(summary = "获取组织详情")
    public ApiResponse<Map<String, Object>> getOrgByOrgId(@PathVariable String orgId) {
        return orgService.getOrgByOrgId(orgId);
    }

    @PostMapping
    @Operation(summary = "创建组织")
    public ApiResponse<Map<String, Object>> createOrg(@RequestBody OrgCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return orgService.createOrg(request, user.getUserId());
    }

    @PutMapping("/{orgId}")
    @Operation(summary = "更新组织")
    public ApiResponse<Map<String, Object>> updateOrg(@PathVariable String orgId, @RequestBody OrgCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return orgService.updateOrg(orgId, request, user.getUserId());
    }

    @DeleteMapping("/{orgId}")
    @Operation(summary = "删除组织")
    public ApiResponse<Void> deleteOrg(@PathVariable String orgId, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return orgService.deleteOrg(orgId, user.getUserId());
    }
}
