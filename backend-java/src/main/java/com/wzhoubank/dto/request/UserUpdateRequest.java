package com.wzhoubank.dto.request;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String userName;
    private String email;
    private String phone;
    private String mobile;
    private String gender;
    private String birthDate;
    private String orgId;
    private String teamId;
    private String userType;
    private String status;
}
