package com.wzhoubank.service;

import com.wzhoubank.dto.request.LoginRequest;
import com.wzhoubank.dto.response.ApiResponse;

import java.util.Map;

public interface AuthService {

    ApiResponse<Map<String, Object>> login(LoginRequest request);

    ApiResponse<Map<String, Object>> refreshToken(String refreshToken);

    ApiResponse<Map<String, Object>> getProfile(String userId);
}
