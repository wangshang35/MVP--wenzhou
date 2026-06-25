package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DictDataCreateRequest {

    @NotBlank(message = "字典编码不能为空")
    private String dictCode;

    @NotBlank(message = "字典值不能为空")
    private String dictValue;

    private String parentDictCode;
    private Integer level;
    private Integer sortOrder;
    private Boolean isDefault;
    private String attributes;
}
