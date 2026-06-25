package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CustomerProfileRequest {

    @NotBlank(message = "企业全称不能为空")
    private String customerName;

    private String unifiedCreditCode;

    private String legalRepresentative;

    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;

    @NotBlank(message = "联系人手机号不能为空")
    private String contactPhone;

    @NotBlank(message = "注册地址不能为空")
    private String registeredAddress;

    private String registeredLongitude;

    private String registeredLatitude;

    @NotBlank(message = "经营地址不能为空")
    private String businessAddress;

    private String businessLongitude;

    private String businessLatitude;

    private String industry;

    private Integer employeeCount;

    private String totalAssets;

    private String annualRevenue;

    private List<String> licensePhotos;

    private List<String> sitePhotos;

    @NotBlank(message = "打卡坐标不能为空")
    private String checkinLongitude;

    @NotBlank(message = "打卡坐标不能为空")
    private String checkinLatitude;

    @NotBlank(message = "打卡地址不能为空")
    private String checkinAddress;
}
