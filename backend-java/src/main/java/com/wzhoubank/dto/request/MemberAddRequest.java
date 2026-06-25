package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 团队成员添加请求DTO
 * 对应需求：团队成员管理 - 2.2 成员添加
 */
@Data
public class MemberAddRequest {

    /** 用户ID列表，至少选择1人 */
    @NotEmpty(message = "请至少选择一个用户")
    private List<Long> userIds;

    /** 成员角色：supervisor(主管)/manager(客户经理)/assistant(助理) */
    @NotBlank(message = "请选择成员角色")
    private String memberRole;

    /** 是否设为负责人 */
    private Boolean isLeader;
}
