package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.LoginRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.entity.OperationLog;
import com.wzhoubank.entity.Role;
import com.wzhoubank.entity.RolePermission;
import com.wzhoubank.entity.User;
import com.wzhoubank.entity.UserRole;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.UnauthorizedException;
import com.wzhoubank.repository.OperationLogRepository;
import com.wzhoubank.repository.RolePermissionRepository;
import com.wzhoubank.repository.RoleRepository;
import com.wzhoubank.repository.UserRepository;
import com.wzhoubank.repository.UserRoleRepository;
import com.wzhoubank.security.JwtTokenProvider;
import com.wzhoubank.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final OperationLogRepository operationLogRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    public ApiResponse<Map<String, Object>> login(LoginRequest request) {
        long startTime = System.currentTimeMillis();
        String traceId = UUID.randomUUID().toString();
        HttpServletRequest httpRequest = getHttpRequest();

        User user = userRepository.findByUserIdOrEmployeeNo(request.getUserId())
                .orElseThrow(() -> {
                    saveLoginLog(request.getUserId(), null, null, traceId, startTime, httpRequest, false, "用户名或密码错误");
                    throw new UnauthorizedException("用户名或密码错误");
                });

        if (user.getStatus() == User.UserStatus.locked) {
            saveLoginLog(user.getUserId(), user.getUserName(), user.getOrgId(), traceId, startTime, httpRequest, false, "账户已被锁定");
            throw new UnauthorizedException("账户已被锁定，请联系管理员");
        }

        if (user.getStatus() == User.UserStatus.deleted) {
            saveLoginLog(user.getUserId(), user.getUserName(), user.getOrgId(), traceId, startTime, httpRequest, false, "账户已被删除");
            throw new UnauthorizedException("账户已被删除");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            int attempts = user.getLoginAttempts() + 1;
            user.setLoginAttempts(attempts);

            if (attempts >= 5) {
                user.setStatus(User.UserStatus.locked);
                user.setLockedAt(LocalDateTime.now());
                user.setLockReason("登录失败次数过多");
                log.warn("User {} locked due to too many login attempts", user.getUserId());
            }
            userRepository.save(user);
            saveLoginLog(user.getUserId(), user.getUserName(), user.getOrgId(), traceId, startTime, httpRequest, false, "密码错误");
            throw new UnauthorizedException("用户名或密码错误");
        }

        user.setLoginAttempts(0);
        user.setLastLoginAt(LocalDateTime.now());
        user.setPasswordChangedAt(LocalDateTime.now());
        userRepository.save(user);

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getUserId(), user.getUserName(), user.getOrgId(),
                user.getUserType() != null ? user.getUserType().name() : "internal");
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUserId());

        saveLoginLog(user.getUserId(), user.getUserName(), user.getOrgId(), traceId, startTime, httpRequest, true, null);

        Map<String, Object> data = new HashMap<>();
        data.put("token", accessToken);
        data.put("refreshToken", refreshToken);
        data.put("userId", user.getUserId());
        data.put("userName", user.getUserName());
        data.put("orgId", user.getOrgId());
        data.put("userType", user.getUserType());

        List<UserRole> userRoles = userRoleRepository.findByUserIdAndStatus(user.getId(), UserRole.UserRoleStatus.active);
        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).toList();

        List<String> roles = new ArrayList<>();
        List<String> permissions = new ArrayList<>();
        if (!roleIds.isEmpty()) {
            List<Role> roleList = roleRepository.findAllById(roleIds);
            roles = roleList.stream()
                    .filter(r -> r.getStatus() == Role.RoleStatus.active)
                    .map(Role::getRoleCode)
                    .collect(Collectors.toList());

            List<RolePermission> rolePermissions = rolePermissionRepository.findByRoleIdIn(roleIds);
            permissions = rolePermissions.stream()
                    .filter(rp -> rp.getAllowed() != null && rp.getAllowed())
                    .map(RolePermission::getActionCode)
                    .distinct()
                    .collect(Collectors.toList());
        }
        data.put("roles", roles);
        data.put("permissions", permissions);

        return ApiResponse.success("登录成功", data);
    }

    private void saveLoginLog(String userId, String userName, String orgId, String traceId,
                              long startTime, HttpServletRequest httpRequest, boolean success, String errorMsg) {
        try {
            OperationLog operationLog = new OperationLog();
            operationLog.setTraceId(traceId);
            operationLog.setUserId(userId);
            operationLog.setUserName(userName);
            operationLog.setOrgId(orgId);
            operationLog.setRequestId(UUID.randomUUID().toString());
            operationLog.setOperationType("login");
            operationLog.setOperationModule("auth");
            operationLog.setOperationDesc("POST /api/auth/login");
            operationLog.setRequestMethod("POST");
            operationLog.setRequestUrl("/api/auth/login");
            operationLog.setResponseCode(success ? "200" : "401");
            operationLog.setOperationStatus(success ? OperationLog.OperationStatus.success : OperationLog.OperationStatus.failure);
            if (errorMsg != null) {
                operationLog.setErrorMessage(errorMsg);
            }
            if (httpRequest != null) {
                operationLog.setClientIp(getClientIp(httpRequest));
                operationLog.setClientDevice(httpRequest.getHeader("User-Agent"));
                operationLog.setServerHost(httpRequest.getServerName());
            }
            operationLog.setExecutionTime((int) (System.currentTimeMillis() - startTime));
            operationLogRepository.save(operationLog);
        } catch (Exception e) {
            log.warn("Failed to save login log: {}", e.getMessage());
        }
    }

    private HttpServletRequest getHttpRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    @Override
    public ApiResponse<Map<String, Object>> refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedException("刷新令牌无效或已过期");
        }

        String userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UnauthorizedException("用户不存在"));

        String newAccessToken = jwtTokenProvider.generateAccessToken(
                user.getUserId(), user.getUserName(), user.getOrgId(),
                user.getUserType() != null ? user.getUserType().name() : "internal");
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getUserId());

        Map<String, Object> data = new HashMap<>();
        data.put("token", newAccessToken);
        data.put("refreshToken", newRefreshToken);

        return ApiResponse.success("刷新成功", data);
    }

    @Override
    public ApiResponse<Map<String, Object>> getProfile(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        List<UserRole> userRoles = userRoleRepository.findByUserIdAndStatus(user.getId(), UserRole.UserRoleStatus.active);

        Map<String, Object> profile = new HashMap<>();
        profile.put("userId", user.getUserId());
        profile.put("userName", user.getUserName());
        profile.put("email", user.getEmail());
        profile.put("phone", user.getPhone());
        profile.put("mobile", user.getMobile());
        profile.put("orgId", user.getOrgId());
        profile.put("teamId", user.getTeamId());
        profile.put("userType", user.getUserType());
        profile.put("status", user.getStatus());
        profile.put("avatar", user.getAvatar());
        profile.put("lastLoginAt", user.getLastLoginAt());

        return ApiResponse.success(profile);
    }
}
