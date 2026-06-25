package com.wzhoubank.controller;

import com.wzhoubank.dto.request.TrajectoryReportRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.service.impl.TrajectoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trajectory")
@RequiredArgsConstructor
@Tag(name = "轨迹管理", description = "位置上报与轨迹查询")
public class TrajectoryController {

    private final TrajectoryService trajectoryService;

    @PostMapping("/report")
    @Operation(summary = "上报位置")
    public ApiResponse<Map<String, Object>> reportLocation(@Valid @RequestBody TrajectoryReportRequest request) {
        return trajectoryService.reportLocation(request);
    }

    @GetMapping("/team/{teamId}")
    @Operation(summary = "获取团队轨迹")
    public ApiResponse<List<Map<String, Object>>> getTeamTrajectory(
            @PathVariable String teamId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return trajectoryService.getTeamTrajectory(teamId, startDate, endDate);
    }

    @GetMapping("/member/{managerId}")
    @Operation(summary = "获取成员轨迹")
    public ApiResponse<List<Map<String, Object>>> getMemberTrajectory(
            @PathVariable String managerId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return trajectoryService.getMemberTrajectory(managerId, startDate, endDate);
    }

    @GetMapping("/realtime")
    @Operation(summary = "获取实时位置")
    public ApiResponse<List<Map<String, Object>>> getRealtimePositions(@RequestParam String teamId) {
        return trajectoryService.getRealtimePositions(teamId);
    }

    @GetMapping("/anomalies")
    @Operation(summary = "获取轨迹异常")
    public ApiResponse<List<Map<String, Object>>> getAnomalies() {
        return trajectoryService.getAnomalies();
    }

    @GetMapping("/team-members/{teamId}")
    @Operation(summary = "获取团队成员列表（含在线状态）")
    public ApiResponse<Map<String, Object>> getTeamMembers(@PathVariable String teamId) {
        return trajectoryService.getTeamMembers(teamId);
    }

    @GetMapping("/stats")
    @Operation(summary = "获取轨迹统计数据")
    public ApiResponse<Map<String, Object>> getTrajectoryStats(
            @RequestParam String teamId,
            @RequestParam(required = false) String managerId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return trajectoryService.getTrajectoryStats(teamId, managerId, startDate, endDate);
    }

    @GetMapping("/alerts/{teamId}")
    @Operation(summary = "获取团队异常预警")
    public ApiResponse<List<Map<String, Object>>> getAnomalyAlerts(@PathVariable String teamId) {
        return trajectoryService.getAnomalyAlerts(teamId);
    }
}
