package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 团队更新请求DTO
 * 对应需求：团队信息管理 - 2.2 编辑团队基本信息 / 2.4 团队描述管理 / 2.5 团队权限设置
 */
@Data
public class TeamUpdateRequest {

    @Size(min = 2, max = 50, message = "团队名称长度2-50字符")
    private String teamName;

    private String teamType;

    /** 所属机构ID */
    private String orgId;

    /** 团队负责人ID */
    private String leaderId;

    /** 团队描述 */
    @Size(max = 2000, message = "团队描述最大2000字符")
    private String description;

    /** 团队职责描述 */
    @Size(max = 2000)
    private String dutyDescription;

    /** 业务范围，权限ID列表，逗号分隔 */
    @Size(max = 500)
    private String businessScope;

    /** 工作目标 */
    @Size(max = 1000)
    private String workGoal;

    private Integer maxMembers;
}
