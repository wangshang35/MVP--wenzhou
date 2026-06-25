package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CustomerImportItem {

    @NotBlank(message = "客户名称不能为空")
    @Size(max = 200, message = "客户名称长度不能超过200个字符")
    private String customerName;

    private String customerType;

    @Size(max = 100, message = "行业长度不能超过100个字符")
    private String industry;

    @Size(max = 500, message = "地址长度不能超过500个字符")
    private String address;

    private String longitude;

    private String latitude;

    @Size(max = 100, message = "联系人姓名长度不能超过100个字符")
    private String contactName;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String contactPhone;

    @Size(max = 100, message = "联系人职位长度不能超过100个字符")
    private String contactPosition;

    private String managerId;

    private String orgId;
}
