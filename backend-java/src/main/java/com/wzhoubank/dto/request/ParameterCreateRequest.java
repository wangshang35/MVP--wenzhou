package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ParameterCreateRequest {

    @NotBlank(message = "参数编码不能为空")
    @Size(max = 100)
    private String paramCode;

    @NotBlank(message = "参数名称不能为空")
    @Size(max = 200)
    private String paramName;

    private String paramValue;
    private String paramType;
    private String paramCategory;
    private String defaultValue;
    private Boolean isSecret;
    private Boolean isSystem;
    private String validValues;
    private String valueMin;
    private String valueMax;
}
