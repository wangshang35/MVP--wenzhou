package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class TemplateCreateRequest {

    @NotBlank(message = "模板编码不能为空")
    private String templateCode;

    @NotBlank(message = "模板名称不能为空")
    private String templateName;

    private String category;
    private String description;
    private List<Map<String, Object>> fields;
    private String layout;
    private Map<String, String> prefillMapping;
}
