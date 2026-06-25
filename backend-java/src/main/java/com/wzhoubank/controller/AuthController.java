package com.wzhoubank.controller;

import com.wzhoubank.dto.request.LoginRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "登录、登出、Token刷新")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新Token")
    public ApiResponse<Map<String, Object>> refreshToken(@RequestBody Map<String, String> body) {
        return authService.refreshToken(body.get("refreshToken"));
    }

    @GetMapping("/profile")
    @Operation(summary = "获取当前用户信息")
    public ApiResponse<Map<String, Object>> getProfile(Authentication authentication) {
        SecurityUser user = (SecurityUser) authentication.getPrincipal();
        return authService.getProfile(user.getUserId());
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public ApiResponse<Void> logout() {
        return ApiResponse.success("登出成功", null);
    }
}
