package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TaskCreateRequest {

    @NotBlank(message = "任务标题不能为空")
    private String taskTitle;

    private String taskDesc;
    private String taskType;
    private String priority;
    private String assigneeId;
    private String dueDate;
}
