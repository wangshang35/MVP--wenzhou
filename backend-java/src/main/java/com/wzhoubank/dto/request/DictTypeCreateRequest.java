package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DictTypeCreateRequest {

    @NotBlank(message = "字典类型编码不能为空")
    private String dictTypeCode;

    @NotBlank(message = "字典类型名称不能为空")
    private String dictTypeName;

    private Boolean isTree;
    private Long parentTypeId;
    private String codePrefix;
    private Integer codeLength;
    private String description;
}
