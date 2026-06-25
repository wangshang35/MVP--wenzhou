package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.MenuCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.entity.Menu;
import com.wzhoubank.entity.MenuPermission;
import com.wzhoubank.entity.Role;
import com.wzhoubank.entity.RolePermission;
import com.wzhoubank.entity.User;
import com.wzhoubank.entity.UserRole;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.MenuRepository;
import com.wzhoubank.repository.MenuPermissionRepository;
import com.wzhoubank.repository.RolePermissionRepository;
import com.wzhoubank.repository.RoleRepository;
import com.wzhoubank.repository.UserRepository;
import com.wzhoubank.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuRepository menuRepository;
    private final MenuPermissionRepository menuPermissionRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;

    public ApiResponse<List<Map<String, Object>>> getMenus() {
        List<Menu> menus = menuRepository.findByStatus(Menu.MenuStatus.active);
        List<Map<String, Object>> result = menus.stream().map(this::toMenuMap).toList();
        return ApiResponse.success(result);
    }

    public ApiResponse<List<Map<String, Object>>> getMenuTree() {
        List<Menu> allMenus = menuRepository.findByStatus(Menu.MenuStatus.active);
        List<Map<String, Object>> tree = buildTree(allMenus, null);
        return ApiResponse.success(tree);
    }

    public ApiResponse<Map<String, Object>> getUserMenuTree(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));

        List<UserRole> userRoles = userRoleRepository.findByUserIdAndStatus(user.getId(), UserRole.UserRoleStatus.active);
        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).toList();

        Set<String> roleCodes = new HashSet<>();
        if (!roleIds.isEmpty()) {
            List<Role> roles = roleRepository.findAllById(roleIds);
            roleCodes = roles.stream()
                    .filter(r -> r.getStatus() == Role.RoleStatus.active)
                    .map(Role::getRoleCode)
                    .collect(Collectors.toSet());
        }

        boolean isSuperAdmin = roleCodes.contains("super_admin");

        List<Menu> allMenus = menuRepository.findByStatus(Menu.MenuStatus.active);
        Set<String> permissions = new HashSet<>();
        List<Map<String, Object>> tree;

        if (isSuperAdmin) {
            tree = buildTree(allMenus, null);
            permissions.add("*");
            for (Menu menu : allMenus) {
                List<MenuPermission> menuPerms = menuPermissionRepository.findByMenuId(menu.getId());
                for (MenuPermission mp : menuPerms) {
                    permissions.add(mp.getPermissionCode());
                }
            }
        } else {
            Set<Long> allowedMenuIds = new HashSet<>();
            if (!roleIds.isEmpty()) {
                List<RolePermission> rolePermissions = rolePermissionRepository.findByRoleIdIn(roleIds);
                for (RolePermission rp : rolePermissions) {
                    if (rp.getAllowed() != null && rp.getAllowed()) {
                        allowedMenuIds.add(rp.getMenuId());
                        permissions.add(rp.getActionCode());
                    }
                }
            }

            Set<Long> finalMenuIds = new HashSet<>();
            for (Menu menu : allMenus) {
                if (allowedMenuIds.contains(menu.getId())) {
                    finalMenuIds.add(menu.getId());
                    addParentMenuIds(allMenus, menu.getParentId(), finalMenuIds);
                }
            }

            List<Menu> filteredMenus = allMenus.stream()
                    .filter(m -> finalMenuIds.contains(m.getId()))
                    .toList();
            tree = buildTree(filteredMenus, null);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("menus", tree);
        result.put("permissions", new ArrayList<>(permissions));
        return ApiResponse.success(result);
    }

    private void addParentMenuIds(List<Menu> allMenus, String parentMenuId, Set<Long> finalMenuIds) {
        if (parentMenuId == null || parentMenuId.isEmpty()) {
            return;
        }
        for (Menu menu : allMenus) {
            if (menu.getMenuId().equals(parentMenuId) && !finalMenuIds.contains(menu.getId())) {
                finalMenuIds.add(menu.getId());
                addParentMenuIds(allMenus, menu.getParentId(), finalMenuIds);
            }
        }
    }

    public ApiResponse<Map<String, Object>> getMenuByMenuId(String menuId) {
        Menu menu = menuRepository.findByMenuId(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("菜单不存在: " + menuId));
        return ApiResponse.success(toMenuMap(menu));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createMenu(MenuCreateRequest request) {
        if (menuRepository.existsByMenuCode(request.getMenuCode())) {
            throw new BusinessException("菜单编码已存在: " + request.getMenuCode());
        }

        Menu menu = new Menu();
        menu.setMenuId(request.getMenuId());
        menu.setMenuName(request.getMenuName());
        menu.setMenuCode(request.getMenuCode());
        menu.setParentId(request.getParentId());
        menu.setLevel(request.getLevel() != null ? request.getLevel() : 1);
        menu.setPath(request.getPath());
        menu.setComponent(request.getComponent());
        menu.setRedirect(request.getRedirect());
        if (request.getMenuType() != null) menu.setMenuType(Menu.MenuType.valueOf(request.getMenuType()));
        menu.setIcon(request.getIcon());
        menu.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        menu.setIsExternal(request.getIsExternal() != null ? request.getIsExternal() : false);
        menu.setIsCache(request.getIsCache() != null ? request.getIsCache() : false);
        menu.setIsHidden(request.getIsHidden() != null ? request.getIsHidden() : false);
        menu.setIsAlwaysShow(request.getIsAlwaysShow() != null ? request.getIsAlwaysShow() : false);

        menu = menuRepository.save(menu);
        log.info("Menu created: {}", menu.getMenuCode());
        return ApiResponse.created(toMenuMap(menu));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateMenu(String menuId, MenuCreateRequest request) {
        Menu menu = menuRepository.findByMenuId(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("菜单不存在: " + menuId));

        if (request.getMenuName() != null) menu.setMenuName(request.getMenuName());
        if (request.getPath() != null) menu.setPath(request.getPath());
        if (request.getComponent() != null) menu.setComponent(request.getComponent());
        if (request.getRedirect() != null) menu.setRedirect(request.getRedirect());
        if (request.getIcon() != null) menu.setIcon(request.getIcon());
        if (request.getSortOrder() != null) menu.setSortOrder(request.getSortOrder());
        if (request.getIsHidden() != null) menu.setIsHidden(request.getIsHidden());
        if (request.getStatus() != null) menu.setStatus(Menu.MenuStatus.valueOf(request.getStatus()));

        menu = menuRepository.save(menu);
        return ApiResponse.success(toMenuMap(menu));
    }

    @Transactional
    public ApiResponse<Void> deleteMenu(String menuId) {
        Menu menu = menuRepository.findByMenuId(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("菜单不存在: " + menuId));

        List<Menu> children = menuRepository.findByParentId(menu.getMenuId());
        if (!children.isEmpty()) {
            throw new BusinessException("存在子菜单，无法删除");
        }

        menu.setStatus(Menu.MenuStatus.inactive);
        menuRepository.save(menu);
        log.info("Menu deleted: {}", menuId);
        return ApiResponse.success("删除成功", null);
    }

    @Transactional
    public ApiResponse<Void> assignMenuPermissions(String menuId, List<Map<String, Object>> permissions) {
        Menu menu = menuRepository.findByMenuId(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("菜单不存在: " + menuId));

        menuPermissionRepository.findByMenuId(menu.getId())
                .forEach(mp -> menuPermissionRepository.delete(mp));

        for (Map<String, Object> perm : permissions) {
            MenuPermission mp = new MenuPermission();
            mp.setMenuId(menu.getId());
            mp.setPermissionName(perm.get("permissionName").toString());
            mp.setPermissionCode(perm.get("permissionCode").toString());
            mp.setPermissionType(perm.get("permissionType") != null ? perm.get("permissionType").toString() : null);
            mp.setDescription(perm.get("description") != null ? perm.get("description").toString() : null);
            menuPermissionRepository.save(mp);
        }
        return ApiResponse.success("权限分配成功", null);
    }

    private List<Map<String, Object>> buildTree(List<Menu> menus, String parentMenuId) {
        return menus.stream()
                .filter(m -> Objects.equals(m.getParentId(), parentMenuId))
                .sorted(Comparator.comparingInt(Menu::getSortOrder))
                .map(m -> {
                    Map<String, Object> map = toMenuMap(m);
                    map.put("children", buildTree(menus, m.getMenuId()));
                    return map;
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> toMenuMap(Menu menu) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", menu.getId());
        map.put("menuId", menu.getMenuId());
        map.put("menuName", menu.getMenuName());
        map.put("menuCode", menu.getMenuCode());
        map.put("parentId", menu.getParentId());
        map.put("level", menu.getLevel());
        map.put("path", menu.getPath());
        map.put("component", menu.getComponent());
        map.put("redirect", menu.getRedirect());
        map.put("menuType", menu.getMenuType());
        map.put("icon", menu.getIcon());
        map.put("sortOrder", menu.getSortOrder());
        map.put("isExternal", menu.getIsExternal());
        map.put("isCache", menu.getIsCache());
        map.put("isHidden", menu.getIsHidden());
        map.put("isAlwaysShow", menu.getIsAlwaysShow());
        map.put("status", menu.getStatus());

        List<MenuPermission> perms = menuPermissionRepository.findByMenuId(menu.getId());
        if (!perms.isEmpty()) {
            map.put("permissions", perms.stream().map(p -> {
                Map<String, Object> pm = new HashMap<>();
                pm.put("id", p.getId());
                pm.put("permissionName", p.getPermissionName());
                pm.put("permissionCode", p.getPermissionCode());
                pm.put("permissionType", p.getPermissionType());
                return pm;
            }).toList());
        }
        return map;
    }
}
