package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class OrgCreateRequest {

    @NotBlank(message = "组织ID不能为空")
    private String orgId;

    @NotBlank(message = "组织编码不能为空")
    @Size(max = 50)
    private String orgCode;

    @NotBlank(message = "组织名称不能为空")
    @Size(max = 200)
    private String orgName;

    private String orgType;
    private Integer orgLevel;
    private Long parentId;
    private Integer sortOrder;
    private String leaderUserId;
    private String contactPhone;
    private String contactEmail;
    private String province;
    private String city;
    private String district;
    private String detailAddress;
    private String longitude;
    private String latitude;
    private LocalDate establishDate;
    private Boolean isVirtual;
}
