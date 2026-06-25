package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class VisitCreateRequest {

    @NotBlank(message = "客户ID不能为空")
    private String customerId;

    private String managerId;

    private String customerName;

    @NotBlank(message = "拜访方式不能为空")
    private String visitMethod;

    @NotBlank(message = "拜访目标不能为空")
    private String visitGoal;

    @NotBlank(message = "拜访内容不能为空")
    private String content;

    @NotBlank(message = "客户意向不能为空")
    private String customerIntention;

    private String visitType;

    private String status;

    @NotBlank(message = "拜访地点不能为空")
    private String address;

    @NotBlank(message = "拜访坐标不能为空")
    private String longitude;

    @NotBlank(message = "拜访坐标不能为空")
    private String latitude;

    private String locationAccuracy;

    private List<String> photos;

    private String audioUrl;

    private Integer audioDuration;

    @NotBlank(message = "拜访时间不能为空")
    private String visitDate;

    private String nextVisitDate;

    private String reminderNote;

    private String reminderTime;

    private String contactPhone;
}
