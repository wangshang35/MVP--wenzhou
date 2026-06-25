package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.RoleCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.entity.Menu;
import com.wzhoubank.entity.Role;
import com.wzhoubank.entity.RolePermission;
import com.wzhoubank.entity.UserRole;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.MenuRepository;
import com.wzhoubank.repository.RoleRepository;
import com.wzhoubank.repository.RolePermissionRepository;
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
public class RoleService {

    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final MenuRepository menuRepository;
    private final UserRoleRepository userRoleRepository;

    public ApiResponse<List<Map<String, Object>>> getRoles() {
        List<Role> roles = roleRepository.findByStatus(Role.RoleStatus.active);
        List<Map<String, Object>> result = roles.stream().map(this::toRoleMap).toList();
        return ApiResponse.success(result);
    }

    public ApiResponse<List<Map<String, Object>>> getRoleTree() {
        List<Role> allRoles = roleRepository.findByStatus(Role.RoleStatus.active);
        List<Map<String, Object>> tree = buildTree(allRoles, null);
        return ApiResponse.success(tree);
    }

    public ApiResponse<Map<String, Object>> getRoleByRoleId(String roleId) {
        Role role = roleRepository.findByRoleId(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + roleId));
        return ApiResponse.success(toRoleMap(role));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createRole(RoleCreateRequest request, String currentUserId) {
        if (roleRepository.existsByRoleCode(request.getRoleCode())) {
            throw new BusinessException("角色编码已存在: " + request.getRoleCode());
        }

        Role role = new Role();
        role.setRoleId(request.getRoleId());
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        if (request.getRoleType() != null) role.setRoleType(Role.RoleType.valueOf(request.getRoleType()));
        role.setParentId(request.getParentId());
        role.setLevel(request.getLevel() != null ? request.getLevel() : 1);
        role.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        role.setDescription(request.getDescription());
        role.setCreatedBy(currentUserId);
        role.setUpdatedBy(currentUserId);

        role = roleRepository.save(role);
        log.info("Role created: {}", role.getRoleCode());
        return ApiResponse.created(toRoleMap(role));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateRole(String roleId, RoleCreateRequest request, String currentUserId) {
        Role role = roleRepository.findByRoleId(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + roleId));

        if (request.getRoleName() != null) role.setRoleName(request.getRoleName());
        if (request.getDescription() != null) role.setDescription(request.getDescription());
        if (request.getSortOrder() != null) role.setSortOrder(request.getSortOrder());
        role.setUpdatedBy(currentUserId);

        role = roleRepository.save(role);
        return ApiResponse.success(toRoleMap(role));
    }

    @Transactional
    public ApiResponse<Void> deleteRole(String roleId, String currentUserId) {
        Role role = roleRepository.findByRoleId(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + roleId));

        List<UserRole> userRoles = userRoleRepository.findByRoleIdAndStatus(role.getId(), UserRole.UserRoleStatus.active);
        if (!userRoles.isEmpty()) {
            throw new BusinessException("该角色下存在活跃用户，无法删除");
        }

        role.setStatus(Role.RoleStatus.deleted);
        role.setUpdatedBy(currentUserId);
        roleRepository.save(role);
        log.info("Role deleted: {}", roleId);
        return ApiResponse.success("删除成功", null);
    }

    @Transactional
    public ApiResponse<Void> assignPermissions(String roleId, List<Map<String, Object>> permissions, String currentUserId) {
        Role role = roleRepository.findByRoleId(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + roleId));

        rolePermissionRepository.deleteByRoleId(role.getId());

        for (Map<String, Object> perm : permissions) {
            String menuIdStr = perm.get("menuId").toString();
            Menu menu = menuRepository.findByMenuId(menuIdStr)
                    .orElseThrow(() -> new ResourceNotFoundException("菜单不存在: " + menuIdStr));

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> actions = (List<Map<String, Object>>) perm.get("actions");
            if (actions != null) {
                for (Map<String, Object> action : actions) {
                    RolePermission rp = new RolePermission();
                    rp.setRoleId(role.getId());
                    rp.setMenuId(menu.getId());
                    rp.setActionCode(action.get("actionCode").toString());
                    rp.setActionName(action.get("actionName") != null ? action.get("actionName").toString() : null);
                    rp.setAllowed(action.get("allowed") != null ? Boolean.parseBoolean(action.get("allowed").toString()) : true);
                    rolePermissionRepository.save(rp);
                }
            }
        }
        return ApiResponse.success("权限分配成功", null);
    }

    public ApiResponse<List<Map<String, Object>>> getRolePermissions(String roleId) {
        Role role = roleRepository.findByRoleId(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + roleId));
        List<RolePermission> perms = rolePermissionRepository.findByRoleId(role.getId());

        Map<String, List<Map<String, Object>>> groupedByMenu = new LinkedHashMap<>();
        for (RolePermission rp : perms) {
            String menuIdStr = menuRepository.findById(rp.getMenuId())
                    .map(Menu::getMenuId)
                    .orElse(String.valueOf(rp.getMenuId()));

            groupedByMenu.computeIfAbsent(menuIdStr, k -> new ArrayList<>());
            Map<String, Object> actionMap = new HashMap<>();
            actionMap.put("actionCode", rp.getActionCode());
            actionMap.put("actionName", rp.getActionName());
            actionMap.put("allowed", rp.getAllowed());
            groupedByMenu.get(menuIdStr).add(actionMap);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : groupedByMenu.entrySet()) {
            Map<String, Object> map = new HashMap<>();
            map.put("menuId", entry.getKey());
            map.put("actions", entry.getValue());
            result.add(map);
        }
        return ApiResponse.success(result);
    }

    private List<Map<String, Object>> buildTree(List<Role> roles, Long parentId) {
        return roles.stream()
                .filter(r -> Objects.equals(r.getParentId(), parentId))
                .map(r -> {
                    Map<String, Object> map = toRoleMap(r);
                    map.put("children", buildTree(roles, r.getId()));
                    return map;
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> toRoleMap(Role role) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", role.getId());
        map.put("roleId", role.getRoleId());
        map.put("roleName", role.getRoleName());
        map.put("roleCode", role.getRoleCode());
        map.put("roleType", role.getRoleType());
        map.put("parentId", role.getParentId());
        map.put("level", role.getLevel());
        map.put("sortOrder", role.getSortOrder());
        map.put("description", role.getDescription());
        map.put("status", role.getStatus());
        map.put("createdAt", role.getCreatedAt());
        return map;
    }
}
