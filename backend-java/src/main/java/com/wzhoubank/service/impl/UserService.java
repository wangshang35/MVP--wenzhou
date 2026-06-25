package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.UserCreateRequest;
import com.wzhoubank.dto.request.UserUpdateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.entity.User;
import com.wzhoubank.entity.UserRole;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.UserRepository;
import com.wzhoubank.repository.UserRoleRepository;
import com.wzhoubank.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public ApiResponse<PageResponse<Map<String, Object>>> getUsers(int page, int pageSize, String keyword, String status, String orgId) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> userPage;

        if (keyword != null && !keyword.isEmpty()) {
            userPage = userRepository.searchByKeyword(keyword, pageable);
        } else if (status != null && !status.isEmpty()) {
            userPage = userRepository.findByStatus(User.UserStatus.valueOf(status), pageable);
        } else if (orgId != null && !orgId.isEmpty()) {
            userPage = userRepository.findByOrgId(orgId, pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }

        List<Map<String, Object>> items = userPage.getContent().stream().map(this::toUserMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, userPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<Map<String, Object>> getUserByUserId(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));
        return ApiResponse.success(toUserMap(user));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createUser(UserCreateRequest request, String currentUserId) {
        if (userRepository.existsByUserId(request.getUserId())) {
            throw new BusinessException("用户ID已存在: " + request.getUserId());
        }
        if (request.getEmployeeNo() != null && !request.getEmployeeNo().isEmpty()
                && userRepository.existsByEmployeeNo(request.getEmployeeNo())) {
            throw new BusinessException("工号已存在: " + request.getEmployeeNo());
        }

        User user = new User();
        user.setUserId(request.getUserId());
        user.setEmployeeNo(request.getEmployeeNo());
        user.setUserName(request.getUserName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setMobile(request.getMobile());
        if (request.getGender() != null) user.setGender(User.Gender.valueOf(request.getGender()));
        user.setOrgId(request.getOrgId());
        user.setTeamId(request.getTeamId());
        if (request.getUserType() != null) user.setUserType(User.UserType.valueOf(request.getUserType()));
        user.setCreatedBy(currentUserId);
        user.setUpdatedBy(currentUserId);

        user = userRepository.save(user);
        log.info("User created: {}", user.getUserId());
        return ApiResponse.created(toUserMap(user));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateUser(String userId, UserUpdateRequest request, String currentUserId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));

        if (request.getUserName() != null) user.setUserName(request.getUserName());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getMobile() != null) user.setMobile(request.getMobile());
        if (request.getGender() != null) user.setGender(User.Gender.valueOf(request.getGender()));
        if (request.getOrgId() != null) user.setOrgId(request.getOrgId());
        if (request.getTeamId() != null) user.setTeamId(request.getTeamId());
        if (request.getUserType() != null) user.setUserType(User.UserType.valueOf(request.getUserType()));
        if (request.getStatus() != null) user.setStatus(User.UserStatus.valueOf(request.getStatus()));
        user.setUpdatedBy(currentUserId);

        user = userRepository.save(user);
        log.info("User updated: {}", userId);
        return ApiResponse.success(toUserMap(user));
    }

    @Transactional
    public ApiResponse<Void> deleteUser(String userId, String currentUserId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));
        user.setStatus(User.UserStatus.deleted);
        user.setDeletedAt(LocalDateTime.now());
        user.setUpdatedBy(currentUserId);
        userRepository.save(user);
        log.info("User deleted: {}", userId);
        return ApiResponse.success("删除成功", null);
    }

    @Transactional
    public ApiResponse<Void> resetPassword(String userId, String newPassword, String currentUserId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setUpdatedBy(currentUserId);
        userRepository.save(user);
        log.info("Password reset for user: {}", userId);
        return ApiResponse.success("密码重置成功", null);
    }

    @Transactional
    public ApiResponse<Void> changePassword(String userId, String oldPassword, String newPassword) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangedAt(LocalDateTime.now());
        userRepository.save(user);
        return ApiResponse.success("密码修改成功", null);
    }

    @Transactional
    public ApiResponse<Void> lockUser(String userId, String reason, String currentUserId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));
        user.setStatus(User.UserStatus.locked);
        user.setLockReason(reason);
        user.setLockedAt(LocalDateTime.now());
        user.setUpdatedBy(currentUserId);
        userRepository.save(user);
        return ApiResponse.success("用户已锁定", null);
    }

    @Transactional
    public ApiResponse<Void> unlockUser(String userId, String currentUserId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));
        user.setStatus(User.UserStatus.active);
        user.setLockReason(null);
        user.setLockedAt(null);
        user.setLoginAttempts(0);
        user.setUpdatedBy(currentUserId);
        userRepository.save(user);
        return ApiResponse.success("用户已解锁", null);
    }

    @Transactional
    public ApiResponse<Void> assignRoles(String userId, List<String> roleIds, String currentUserId) {
        log.info("开始分配角色: userId={}, roleIds={}, operator={}", userId, roleIds, currentUserId);

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));

        if (roleIds == null) {
            roleIds = Collections.emptyList();
        }

        List<UserRole> existingRoles = userRoleRepository.findByUserId(user.getId());
        Map<Long, UserRole> existingRoleMap = existingRoles.stream()
                .collect(Collectors.toMap(UserRole::getRoleId, ur -> ur, (a, b) -> a));

        Set<Long> targetRoleDbIds = new HashSet<>();
        for (String roleId : roleIds) {
            roleRepository.findByRoleId(roleId).ifPresent(role -> {
                targetRoleDbIds.add(role.getId());
            });
        }

        for (UserRole ur : existingRoles) {
            if (targetRoleDbIds.contains(ur.getRoleId())) {
                ur.setStatus(UserRole.UserRoleStatus.active);
                ur.setAssignedBy(currentUserId);
                ur.setAssignedAt(LocalDateTime.now());
            } else {
                ur.setStatus(UserRole.UserRoleStatus.revoked);
            }
            userRoleRepository.save(ur);
        }

        for (Long roleDbId : targetRoleDbIds) {
            if (!existingRoleMap.containsKey(roleDbId)) {
                UserRole userRole = new UserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleDbId);
                userRole.setAssignedBy(currentUserId);
                userRole.setAssignedAt(LocalDateTime.now());
                userRole.setStatus(UserRole.UserRoleStatus.active);
                userRoleRepository.save(userRole);
            }
        }

        log.info("角色分配完成: userId={}, assignedRoles={}", userId, targetRoleDbIds.size());
        return ApiResponse.success("角色分配成功", null);
    }

    public ApiResponse<List<Map<String, Object>>> getUserRoles(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));
        List<UserRole> userRoles = userRoleRepository.findByUserIdAndStatus(user.getId(), UserRole.UserRoleStatus.active);
        List<Map<String, Object>> roles = userRoles.stream().map(ur -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", ur.getId());
            roleRepository.findById(ur.getRoleId()).ifPresent(role -> {
                map.put("roleId", role.getRoleId());
                map.put("roleName", role.getRoleName());
                map.put("roleCode", role.getRoleCode());
            });
            map.put("assignedAt", ur.getAssignedAt());
            map.put("status", ur.getStatus());
            return map;
        }).toList();
        return ApiResponse.success(roles);
    }

    private Map<String, Object> toUserMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("userId", user.getUserId());
        map.put("employeeNo", user.getEmployeeNo());
        map.put("userName", user.getUserName());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("mobile", user.getMobile());
        map.put("gender", user.getGender());
        map.put("orgId", user.getOrgId());
        map.put("teamId", user.getTeamId());
        map.put("userType", user.getUserType());
        map.put("status", user.getStatus());
        map.put("lastLoginAt", user.getLastLoginAt());
        map.put("createdAt", user.getCreatedAt());
        map.put("updatedAt", user.getUpdatedAt());

        List<UserRole> userRoles = userRoleRepository.findByUserIdAndStatus(user.getId(), UserRole.UserRoleStatus.active);
        List<Map<String, String>> roles = userRoles.stream().map(ur -> {
            Map<String, String> rm = new HashMap<>();
            roleRepository.findById(ur.getRoleId()).ifPresent(role -> {
                rm.put("roleId", role.getRoleId());
                rm.put("roleName", role.getRoleName());
                rm.put("roleCode", role.getRoleCode());
            });
            return rm;
        }).filter(rm -> !rm.isEmpty()).toList();
        map.put("roles", roles);

        return map;
    }
}
