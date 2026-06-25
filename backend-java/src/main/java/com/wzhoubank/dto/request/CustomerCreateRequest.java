package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CustomerCreateRequest {

    @NotBlank(message = "客户名称不能为空")
    private String customerName;

    private String customerType;
    private String industry;
    private String address;
    private String longitude;
    private String latitude;
    private String contactName;
    private String contactPhone;
    private String contactPosition;
    private String managerId;
    private String orgId;
}
