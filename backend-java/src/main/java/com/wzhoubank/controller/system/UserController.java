package com.wzhoubank.controller.system;

import com.wzhoubank.dto.request.UserCreateRequest;
import com.wzhoubank.dto.request.UserUpdateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "系统用户CRUD操作")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "获取用户列表")
    public ApiResponse<PageResponse<Map<String, Object>>> getUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orgId) {
        return userService.getUsers(page, pageSize, keyword, status, orgId);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "获取用户详情")
    public ApiResponse<Map<String, Object>> getUserByUserId(@PathVariable String userId) {
        return userService.getUserByUserId(userId);
    }

    @PostMapping
    @Operation(summary = "创建用户")
    public ApiResponse<Map<String, Object>> createUser(@RequestBody UserCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return userService.createUser(request, user.getUserId());
    }

    @PutMapping("/{userId}")
    @Operation(summary = "更新用户")
    public ApiResponse<Map<String, Object>> updateUser(@PathVariable String userId, @RequestBody UserUpdateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return userService.updateUser(userId, request, user.getUserId());
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "删除用户")
    public ApiResponse<Void> deleteUser(@PathVariable String userId, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return userService.deleteUser(userId, user.getUserId());
    }

    @PostMapping("/{userId}/password/reset")
    @Operation(summary = "重置密码")
    public ApiResponse<Void> resetPassword(@PathVariable String userId, @RequestBody Map<String, String> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return userService.resetPassword(userId, body.get("newPassword"), user.getUserId());
    }

    @PutMapping("/{userId}/password")
    @Operation(summary = "修改密码")
    public ApiResponse<Void> changePassword(@PathVariable String userId, @RequestBody Map<String, String> body) {
        return userService.changePassword(userId, body.get("oldPassword"), body.get("newPassword"));
    }

    @PostMapping("/{userId}/roles")
    @Operation(summary = "分配角色")
    public ApiResponse<Void> assignRoles(@PathVariable String userId, @RequestBody Map<String, List<String>> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        List<String> roleIds = body.getOrDefault("roleIds", List.of());
        return userService.assignRoles(userId, roleIds, user.getUserId());
    }

    @GetMapping("/{userId}/roles")
    @Operation(summary = "获取用户角色")
    public ApiResponse<List<Map<String, Object>>> getUserRoles(@PathVariable String userId) {
        return userService.getUserRoles(userId);
    }

    @PostMapping("/{userId}/lock")
    @Operation(summary = "锁定用户")
    public ApiResponse<Void> lockUser(@PathVariable String userId, @RequestBody Map<String, String> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return userService.lockUser(userId, body.get("reason"), user.getUserId());
    }

    @PostMapping("/{userId}/unlock")
    @Operation(summary = "解锁用户")
    public ApiResponse<Void> unlockUser(@PathVariable String userId, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return userService.unlockUser(userId, user.getUserId());
    }
}
