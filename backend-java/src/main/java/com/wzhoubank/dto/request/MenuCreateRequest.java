package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MenuCreateRequest {

    @NotBlank(message = "菜单ID不能为空")
    private String menuId;

    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 100)
    private String menuName;

    @NotBlank(message = "菜单编码不能为空")
    @Size(max = 100)
    private String menuCode;

    private String parentId;
    private Integer level;
    private String path;
    private String component;
    private String redirect;
    private String menuType;
    private String icon;
    private Integer sortOrder;
    private Boolean isExternal;
    private Boolean isCache;
    private Boolean isHidden;
    private Boolean isAlwaysShow;
    private String status;
}
