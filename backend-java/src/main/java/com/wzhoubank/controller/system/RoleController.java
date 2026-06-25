package com.wzhoubank.controller.system;

import com.wzhoubank.dto.request.RoleCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/roles")
@RequiredArgsConstructor
@Tag(name = "角色管理", description = "系统角色CRUD操作")
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @Operation(summary = "获取角色列表")
    public ApiResponse<List<Map<String, Object>>> getRoles() {
        return roleService.getRoles();
    }

    @GetMapping("/tree")
    @Operation(summary = "获取角色树")
    public ApiResponse<List<Map<String, Object>>> getRoleTree() {
        return roleService.getRoleTree();
    }

    @GetMapping("/{roleId}")
    @Operation(summary = "获取角色详情")
    public ApiResponse<Map<String, Object>> getRoleByRoleId(@PathVariable String roleId) {
        return roleService.getRoleByRoleId(roleId);
    }

    @PostMapping
    @Operation(summary = "创建角色")
    public ApiResponse<Map<String, Object>> createRole(@RequestBody RoleCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return roleService.createRole(request, user.getUserId());
    }

    @PutMapping("/{roleId}")
    @Operation(summary = "更新角色")
    public ApiResponse<Map<String, Object>> updateRole(@PathVariable String roleId, @RequestBody RoleCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return roleService.updateRole(roleId, request, user.getUserId());
    }

    @DeleteMapping("/{roleId}")
    @Operation(summary = "删除角色")
    public ApiResponse<Void> deleteRole(@PathVariable String roleId, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return roleService.deleteRole(roleId, user.getUserId());
    }

    @PostMapping("/{roleId}/permissions")
    @Operation(summary = "分配权限")
    public ApiResponse<Void> assignPermissions(@PathVariable String roleId, @RequestBody Map<String, Object> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> permissions = (List<Map<String, Object>>) body.get("permissions");
        return roleService.assignPermissions(roleId, permissions != null ? permissions : List.of(), user.getUserId());
    }

    @GetMapping("/{roleId}/permissions")
    @Operation(summary = "获取角色权限")
    public ApiResponse<List<Map<String, Object>>> getRolePermissions(@PathVariable String roleId) {
        return roleService.getRolePermissions(roleId);
    }
}
