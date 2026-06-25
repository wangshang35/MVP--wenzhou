package com.wzhoubank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TrajectoryReportRequest {

    @NotBlank(message = "经理ID不能为空")
    private String managerId;

    @NotNull(message = "经度不能为空")
    private BigDecimal longitude;

    @NotNull(message = "纬度不能为空")
    private BigDecimal latitude;

    private BigDecimal accuracy;
    private BigDecimal altitude;
    private BigDecimal speed;
    private BigDecimal heading;
}
