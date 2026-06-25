package com.wzhoubank.controller.system;

import com.wzhoubank.dto.request.MenuCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/menus")
@RequiredArgsConstructor
@Tag(name = "菜单管理", description = "系统菜单CRUD操作")
public class MenuController {

    private final MenuService menuService;

    @GetMapping
    @Operation(summary = "获取菜单列表")
    public ApiResponse<List<Map<String, Object>>> getMenus() {
        return menuService.getMenus();
    }

    @GetMapping("/tree")
    @Operation(summary = "获取菜单树")
    public ApiResponse<List<Map<String, Object>>> getMenuTree() {
        return menuService.getMenuTree();
    }

    @GetMapping("/user")
    @Operation(summary = "获取当前用户菜单树")
    public ApiResponse<Map<String, Object>> getUserMenuTree(Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return menuService.getUserMenuTree(user.getUserId());
    }

    @GetMapping("/{menuId}")
    @Operation(summary = "获取菜单详情")
    public ApiResponse<Map<String, Object>> getMenuByMenuId(@PathVariable String menuId) {
        return menuService.getMenuByMenuId(menuId);
    }

    @PostMapping
    @Operation(summary = "创建菜单")
    public ApiResponse<Map<String, Object>> createMenu(@RequestBody MenuCreateRequest request) {
        return menuService.createMenu(request);
    }

    @PutMapping("/{menuId}")
    @Operation(summary = "更新菜单")
    public ApiResponse<Map<String, Object>> updateMenu(@PathVariable String menuId, @RequestBody MenuCreateRequest request) {
        return menuService.updateMenu(menuId, request);
    }

    @DeleteMapping("/{menuId}")
    @Operation(summary = "删除菜单")
    public ApiResponse<Void> deleteMenu(@PathVariable String menuId) {
        return menuService.deleteMenu(menuId);
    }

    @PostMapping("/{menuId}/permissions")
    @Operation(summary = "分配菜单权限")
    public ApiResponse<Void> assignMenuPermissions(@PathVariable String menuId, @RequestBody List<Map<String, Object>> permissions) {
        return menuService.assignMenuPermissions(menuId, permissions);
    }
}
