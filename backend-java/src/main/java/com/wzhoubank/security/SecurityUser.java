package com.wzhoubank.security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SecurityUser {
    private String userId;
    private String userName;
    private String orgId;
    private String userType;
}
