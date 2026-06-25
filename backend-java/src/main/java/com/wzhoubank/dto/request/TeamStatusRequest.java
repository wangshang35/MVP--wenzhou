package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 团队状态变更请求DTO
 * 对应需求：团队信息管理 - 2.3 团队状态管理
 * 操作类型：enable(启用)/disable(停用)/dissolve(解散)
 */
@Data
public class TeamStatusRequest {

    /** 操作类型：enable/disable/dissolve */
    @NotBlank(message = "操作类型不能为空")
    private String action;

    /** 解散原因，解散时必填 */
    private String reason;

    /** 解散确认，解散时必须为true */
    @NotNull(message = "解散确认不能为空")
    private Boolean confirmed;
}
