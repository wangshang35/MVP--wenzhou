package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RoleCreateRequest {

    @NotBlank(message = "角色ID不能为空")
    private String roleId;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 100)
    private String roleName;

    @NotBlank(message = "角色编码不能为空")
    @Size(max = 50)
    private String roleCode;

    private String roleType;
    private Long parentId;
    private Integer level;
    private Integer sortOrder;
    private String description;
}
