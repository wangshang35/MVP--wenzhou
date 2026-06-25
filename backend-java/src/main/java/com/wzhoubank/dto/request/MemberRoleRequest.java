package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 成员角色变更请求DTO
 * 对应需求：团队成员管理 - 2.4 成员角色分配
 */
@Data
public class MemberRoleRequest {

    /** 成员角色：supervisor(主管)/manager(客户经理)/assistant(助理) */
    @NotBlank(message = "角色不能为空")
    private String memberRole;
}
