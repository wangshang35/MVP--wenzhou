package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserCreateRequest {

    @NotBlank(message = "用户ID不能为空")
    @Size(max = 50, message = "用户ID长度不能超过50")
    private String userId;

    @Size(max = 30, message = "工号长度不能超过30")
    private String employeeNo;

    @NotBlank(message = "用户名不能为空")
    @Size(max = 100, message = "用户名长度不能超过100")
    private String userName;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 50, message = "密码长度6-50位")
    private String password;

    private String email;
    private String phone;
    private String mobile;
    private String gender;
    private String birthDate;
    private String orgId;
    private String teamId;
    private String userType;
}
