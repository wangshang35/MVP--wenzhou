package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 团队创建请求DTO
 * 对应需求：团队信息管理 - 2.2 团队创建与配置
 */
@Data
public class TeamCreateRequest {

    @NotBlank(message = "团队ID不能为空")
    private String teamId;

    @NotBlank(message = "团队编码不能为空")
    @Size(max = 50)
    private String teamCode;

    @NotBlank(message = "团队名称不能为空")
    @Size(min = 2, max = 50, message = "团队名称长度2-50字符")
    private String teamName;

    private String teamType;

    /** 所属机构ID，必填 */
    @NotBlank(message = "所属机构不能为空")
    private String orgId;

    /** 团队负责人ID，必填 */
    @NotBlank(message = "团队负责人不能为空")
    private String leaderId;

    /** 团队描述，可选，最大2000字符 */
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
