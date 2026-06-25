package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 成员状态变更请求DTO
 * 对应需求：团队成员管理 - 2.5 成员状态管理
 * 状态：active(在职)/vacation(休假)/resigned(离职)
 */
@Data
public class MemberStatusRequest {

    /** 状态：active/vacation/resigned */
    @NotBlank(message = "状态不能为空")
    private String workStatus;

    /** 离职时确认回收客户 */
    @NotNull(message = "请确认客户处理方式")
    private Boolean confirmRecallCustomers;

    /** 客户处理方式：pool(退回公共池)/transfer(转移给其他成员) */
    private String customerHandleType;

    /** 转移目标成员ID，转移时必填 */
    private Long targetMemberId;
}
