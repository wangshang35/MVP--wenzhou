package com.wzhoubank.controller.system;

import com.wzhoubank.dto.request.*;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.security.SecurityUser;
import com.wzhoubank.service.impl.TeamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 团队管理控制器
 * 涵盖：团队信息管理 + 团队成员管理
 */
@RestController
@RequestMapping("/api/system/teams")
@RequiredArgsConstructor
@Tag(name = "团队管理", description = "团队信息管理与团队成员管理")
public class TeamController {

    private final TeamService teamService;

    // ==================== 团队信息管理 ====================

    @GetMapping
    @Operation(summary = "获取团队列表", description = "支持按机构、状态、名称筛选")
    public ApiResponse<PageResponse<Map<String, Object>>> getTeams(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String orgId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String teamName) {
        return teamService.getTeams(page, pageSize, orgId, status, teamName);
    }

    @GetMapping("/{teamId}")
    @Operation(summary = "获取团队详情")
    public ApiResponse<Map<String, Object>> getTeamByTeamId(@PathVariable String teamId) {
        return teamService.getTeamByTeamId(teamId);
    }

    @PostMapping
    @Operation(summary = "创建团队", description = "团队名称不可重复（同一机构内），默认状态为启用")
    public ApiResponse<Map<String, Object>> createTeam(
            @RequestBody TeamCreateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return teamService.createTeam(request, user.getUserId());
    }

    @PutMapping("/{teamId}")
    @Operation(summary = "更新团队信息", description = "编辑团队基本信息、描述、业务范围等")
    public ApiResponse<Map<String, Object>> updateTeam(
            @PathVariable String teamId, @RequestBody TeamUpdateRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return teamService.updateTeam(teamId, request, user.getUserId());
    }

    @PutMapping("/{teamId}/status")
    @Operation(summary = "团队状态变更", description = "启用/停用/解散，解散需二次确认")
    public ApiResponse<Map<String, Object>> changeTeamStatus(
            @PathVariable String teamId, @RequestBody TeamStatusRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return teamService.changeTeamStatus(teamId, request, user.getUserId());
    }

    @DeleteMapping("/{teamId}")
    @Operation(summary = "解散团队", description = "解散团队，需二次确认，保留历史数据")
    public ApiResponse<Void> dissolveTeam(
            @PathVariable String teamId, @RequestBody Map<String, String> body, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        TeamStatusRequest request = new TeamStatusRequest();
        request.setAction("dissolve");
        request.setReason(body.get("reason"));
        request.setConfirmed(true);
        teamService.changeTeamStatus(teamId, request, user.getUserId());
        return ApiResponse.success("团队已解散", null);
    }

    // ==================== 团队成员管理 ====================

    @GetMapping("/{teamId}/members")
    @Operation(summary = "获取团队成员列表", description = "按最近登录时间排序")
    public ApiResponse<List<Map<String, Object>>> getTeamMembers(@PathVariable String teamId) {
        return teamService.getTeamMembers(teamId);
    }

    @PostMapping("/{teamId}/members")
    @Operation(summary = "添加团队成员", description = "支持批量添加，分配角色")
    public ApiResponse<Map<String, Object>> addTeamMembers(
            @PathVariable String teamId, @RequestBody MemberAddRequest request, Authentication auth) {
        SecurityUser user = (SecurityUser) auth.getPrincipal();
        return teamService.addTeamMembers(teamId, request, user.getUserId());
    }

    @DeleteMapping("/{teamId}/members/{userId}")
    @Operation(summary = "移除团队成员", description = "移除后需处理名下客户")
    public ApiResponse<Map<String, Object>> removeTeamMember(
            @PathVariable String teamId,
            @PathVariable Long userId,
            @RequestParam(required = false, defaultValue = "pool") String customerHandleType,
            @RequestParam(required = false) Long targetMemberId) {
        return teamService.removeTeamMember(teamId, userId, customerHandleType, targetMemberId);
    }

    @PutMapping("/{teamId}/members/{userId}/role")
    @Operation(summary = "变更成员角色", description = "主管/客户经理/助理，确保至少一名主管")
    public ApiResponse<Map<String, Object>> changeMemberRole(
            @PathVariable String teamId, @PathVariable Long userId, @RequestBody MemberRoleRequest request) {
        return teamService.changeMemberRole(teamId, userId, request);
    }

    @PutMapping("/{teamId}/members/{userId}/status")
    @Operation(summary = "变更成员工作状态", description = "在职/休假/离职，离职需确认客户处理")
    public ApiResponse<Map<String, Object>> changeMemberWorkStatus(
            @PathVariable String teamId, @PathVariable Long userId, @RequestBody MemberStatusRequest request) {
        return teamService.changeMemberWorkStatus(teamId, userId, request);
    }

    @GetMapping("/{teamId}/members/{userId}/detail")
    @Operation(summary = "获取成员详情", description = "含客户分布统计")
    public ApiResponse<Map<String, Object>> getMemberDetail(
            @PathVariable String teamId, @PathVariable Long userId) {
        return teamService.getMemberDetail(teamId, userId);
    }

    // ==================== 辅助接口 ====================

    @GetMapping("/organizations")
    @Operation(summary = "获取机构列表", description = "用于下拉选择")
    public ApiResponse<List<Map<String, Object>>> getOrganizations() {
        return teamService.getOrganizations();
    }

    @GetMapping("/available-users")
    @Operation(summary = "获取可添加用户列表", description = "用于成员添加下拉选择")
    public ApiResponse<List<Map<String, Object>>> getAvailableUsers(
            @RequestParam(required = false) String keyword) {
        return teamService.getAvailableUsers(keyword);
    }
}
