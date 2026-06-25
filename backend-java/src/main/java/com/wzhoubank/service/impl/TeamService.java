package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.*;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.entity.Organization;
import com.wzhoubank.entity.SysTeam;
import com.wzhoubank.entity.TeamMember;
import com.wzhoubank.entity.User;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.OrganizationRepository;
import com.wzhoubank.repository.SysTeamRepository;
import com.wzhoubank.repository.TeamMemberRepository;
import com.wzhoubank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 团队管理服务
 * 涵盖：团队信息管理（创建/编辑/状态管理/描述管理/权限设置）
 *       团队成员管理（添加/移除/角色分配/状态管理/详情查看）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeamService {

    private final SysTeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    // ==================== 团队信息管理 ====================

    /**
     * 获取团队列表（支持按机构、状态、名称筛选）
     * 对应需求：团队信息管理 - 2.1 团队基本信息展示
     */
    public ApiResponse<PageResponse<Map<String, Object>>> getTeams(
            int page, int pageSize, String orgId, String status, String teamName) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<SysTeam> teamPage;

        // 根据筛选条件组合查询
        boolean hasOrgId = orgId != null && !orgId.isEmpty();
        boolean hasStatus = status != null && !status.isEmpty();
        boolean hasName = teamName != null && !teamName.isEmpty();

        if (hasOrgId && hasStatus && hasName) {
            SysTeam.TeamStatus teamStatus = SysTeam.TeamStatus.valueOf(status);
            teamPage = teamRepository.findByOrgIdAndStatusAndTeamNameContaining(orgId, teamStatus, teamName, pageable);
        } else if (hasOrgId && hasStatus) {
            SysTeam.TeamStatus teamStatus = SysTeam.TeamStatus.valueOf(status);
            teamPage = teamRepository.findByOrgIdAndStatus(orgId, teamStatus, pageable);
        } else if (hasOrgId && hasName) {
            teamPage = teamRepository.findByOrgIdAndTeamNameContaining(orgId, teamName, pageable);
        } else if (hasStatus && hasName) {
            SysTeam.TeamStatus teamStatus = SysTeam.TeamStatus.valueOf(status);
            teamPage = teamRepository.findByTeamNameContainingAndStatus(teamName, teamStatus, pageable);
        } else if (hasOrgId) {
            teamPage = teamRepository.findByOrgId(orgId, pageable);
        } else if (hasStatus) {
            SysTeam.TeamStatus teamStatus = SysTeam.TeamStatus.valueOf(status);
            teamPage = teamRepository.findByStatus(teamStatus, pageable);
        } else if (hasName) {
            teamPage = teamRepository.findByTeamNameContaining(teamName, pageable);
        } else {
            // 默认查询所有未解散的团队
            teamPage = teamRepository.findAllNotDissolved(pageable);
        }

        List<Map<String, Object>> items = teamPage.getContent().stream().map(this::toTeamMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, teamPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    /**
     * 获取团队详情
     * 对应需求：团队信息管理 - 2.1 团队基本信息展示
     */
    public ApiResponse<Map<String, Object>> getTeamByTeamId(String teamId) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("团队不存在: " + teamId));
        return ApiResponse.success(toTeamMap(team));
    }

    /**
     * 创建团队
     * 对应需求：团队信息管理 - 2.2 团队创建与配置
     * 规则：团队名称不可重复（同一机构内）、负责人必须是系统内有效用户、默认状态为启用
     */
    @Transactional
    public ApiResponse<Map<String, Object>> createTeam(TeamCreateRequest request, String currentUserId) {
        // 校验团队名称在同一机构内不重复
        if (teamRepository.existsByTeamNameAndOrgId(request.getTeamName(), request.getOrgId())) {
            throw new BusinessException("团队名称已存在，请使用其他名称");
        }

        // 校验团队编码唯一
        if (teamRepository.existsByTeamCode(request.getTeamCode())) {
            throw new BusinessException("团队编码已存在: " + request.getTeamCode());
        }

        // 校验所属机构存在
        organizationRepository.findByOrgId(request.getOrgId())
                .orElseThrow(() -> new BusinessException("所选机构不存在"));

        // 校验负责人是系统有效用户
        userRepository.findByUserId(request.getLeaderId())
                .orElseThrow(() -> new BusinessException("所选负责人不是系统有效用户"));

        SysTeam team = new SysTeam();
        team.setTeamId(request.getTeamId());
        team.setTeamCode(request.getTeamCode());
        team.setTeamName(request.getTeamName());
        team.setTeamType(request.getTeamType());
        team.setOrgId(request.getOrgId());
        team.setLeaderId(request.getLeaderId());
        team.setDescription(request.getDescription());
        team.setDutyDescription(request.getDutyDescription());
        team.setBusinessScope(request.getBusinessScope());
        team.setWorkGoal(request.getWorkGoal());
        team.setMaxMembers(request.getMaxMembers() != null ? request.getMaxMembers() : 50);
        team.setCreatedBy(currentUserId);
        team.setUpdatedBy(currentUserId);
        // 默认状态为启用
        team.setStatus(SysTeam.TeamStatus.active);

        team = teamRepository.save(team);
        log.info("团队创建成功: {}, 创建人: {}", team.getTeamCode(), currentUserId);
        return ApiResponse.created(toTeamMap(team));
    }

    /**
     * 更新团队基本信息
     * 对应需求：团队信息管理 - 2.2 编辑团队基本信息 / 2.4 团队描述管理 / 2.5 团队权限设置
     */
    @Transactional
    public ApiResponse<Map<String, Object>> updateTeam(String teamId, TeamUpdateRequest request, String currentUserId) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("团队不存在: " + teamId));

        // 已解散的团队不可编辑
        if (team.getStatus() == SysTeam.TeamStatus.dissolved) {
            throw new BusinessException("已解散的团队不可编辑");
        }

        // 如果修改了团队名称，校验同一机构内不重复
        if (request.getTeamName() != null && !request.getTeamName().equals(team.getTeamName())) {
            if (teamRepository.existsByTeamNameAndOrgIdExcluding(request.getTeamName(), team.getOrgId(), teamId)) {
                throw new BusinessException("团队名称已存在，请使用其他名称");
            }
            team.setTeamName(request.getTeamName());
        }

        // 如果修改了负责人，校验新负责人是有效用户
        if (request.getLeaderId() != null && !request.getLeaderId().equals(team.getLeaderId())) {
            userRepository.findByUserId(request.getLeaderId())
                    .orElseThrow(() -> new BusinessException("所选负责人不是系统有效用户"));
            team.setLeaderId(request.getLeaderId());
        }

        if (request.getTeamType() != null) team.setTeamType(request.getTeamType());
        if (request.getOrgId() != null) team.setOrgId(request.getOrgId());
        if (request.getDescription() != null) team.setDescription(request.getDescription());
        if (request.getDutyDescription() != null) team.setDutyDescription(request.getDutyDescription());
        if (request.getBusinessScope() != null) team.setBusinessScope(request.getBusinessScope());
        if (request.getWorkGoal() != null) team.setWorkGoal(request.getWorkGoal());
        if (request.getMaxMembers() != null) team.setMaxMembers(request.getMaxMembers());
        team.setUpdatedBy(currentUserId);

        team = teamRepository.save(team);
        log.info("团队更新成功: {}, 更新人: {}", teamId, currentUserId);
        return ApiResponse.success(toTeamMap(team));
    }

    /**
     * 团队状态变更（启用/停用/解散）
     * 对应需求：团队信息管理 - 2.3 团队状态管理
     * 规则：启用-可正常分配任务、停用-暂停接收新任务、解散-保留历史数据不再接受新任务
     */
    @Transactional
    public ApiResponse<Map<String, Object>> changeTeamStatus(String teamId, TeamStatusRequest request, String currentUserId) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("团队不存在: " + teamId));

        String action = request.getAction();
        Map<String, Object> result = new HashMap<>();

        switch (action) {
            case "enable":
                // 启用团队
                if (team.getStatus() == SysTeam.TeamStatus.active) {
                    throw new BusinessException("团队已是启用状态");
                }
                if (team.getStatus() == SysTeam.TeamStatus.dissolved) {
                    throw new BusinessException("已解散的团队不可重新启用");
                }
                team.setStatus(SysTeam.TeamStatus.active);
                result.put("status", "active");
                log.info("团队启用: {}", teamId);
                break;

            case "disable":
                // 停用团队
                if (team.getStatus() == SysTeam.TeamStatus.inactive) {
                    throw new BusinessException("团队已是停用状态");
                }
                if (team.getStatus() == SysTeam.TeamStatus.dissolved) {
                    throw new BusinessException("已解散的团队不可停用");
                }
                team.setStatus(SysTeam.TeamStatus.inactive);
                result.put("status", "inactive");
                log.info("团队停用: {}", teamId);
                break;

            case "dissolve":
                // 解散团队，需二次确认
                if (team.getStatus() == SysTeam.TeamStatus.dissolved) {
                    throw new BusinessException("团队已解散");
                }
                if (request.getConfirmed() == null || !request.getConfirmed()) {
                    throw new BusinessException("解散团队需确认操作");
                }
                team.setStatus(SysTeam.TeamStatus.dissolved);
                team.setDissolveDate(java.time.LocalDateTime.now());
                team.setDissolveReason(request.getReason());

                // 解散后成员自动解除关联
                teamMemberRepository.findByTeamIdAndStatus(team.getId(), TeamMember.TeamMemberStatus.active).forEach(tm -> {
                    tm.setStatus(TeamMember.TeamMemberStatus.left);
                    tm.setLeaveDate(LocalDate.now());
                    tm.setLeaveReason("团队解散");
                    teamMemberRepository.save(tm);
                });

                result.put("status", "dissolved");
                log.info("团队解散: {}, 原因: {}", teamId, request.getReason());
                break;

            default:
                throw new BusinessException("不支持的操作类型: " + action);
        }

        team.setUpdatedBy(currentUserId);
        teamRepository.save(team);
        result.put("teamId", teamId);
        return ApiResponse.success(result);
    }

    // ==================== 团队成员管理 ====================

    /**
     * 获取团队成员列表
     * 对应需求：团队成员管理 - 2.1 成员列表展示
     * 默认按最近登录时间排序
     */
    public ApiResponse<List<Map<String, Object>>> getTeamMembers(String teamId) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("团队不存在: " + teamId));
        List<TeamMember> members = teamMemberRepository.findActiveMembersByTeamId(team.getId());

        List<Map<String, Object>> result = members.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("userId", m.getUserId());
            map.put("isLeader", m.getIsLeader());
            map.put("isPrimary", m.getIsPrimary());
            map.put("joinDate", m.getJoinDate());
            map.put("memberRole", m.getMemberRole());
            map.put("workStatus", m.getWorkStatus());
            map.put("status", m.getStatus());

            // 关联用户信息
            userRepository.findById(m.getUserId()).ifPresent(user -> {
                map.put("userName", user.getUserName());
                map.put("employeeNo", user.getEmployeeNo());
                map.put("mobile", user.getMobile());
                map.put("lastLoginAt", user.getLastLoginAt());
                map.put("avatar", user.getAvatar());
            });
            return map;
        }).toList();

        // 按最近登录时间排序，最近登录的优先显示
        result = result.stream()
                .sorted((a, b) -> {
                    Object loginA = a.get("lastLoginAt");
                    Object loginB = b.get("lastLoginAt");
                    if (loginA == null && loginB == null) return 0;
                    if (loginA == null) return 1;
                    if (loginB == null) return -1;
                    return loginB.toString().compareTo(loginA.toString());
                })
                .toList();

        return ApiResponse.success(result);
    }

    /**
     * 添加团队成员
     * 对应需求：团队成员管理 - 2.2 成员添加
     * 规则：用户必须未被其他团队占用或允许兼职、默认角色为客户经理
     */
    @Transactional
    public ApiResponse<Map<String, Object>> addTeamMembers(String teamId, MemberAddRequest request, String currentUserId) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("团队不存在: " + teamId));

        // 团队必须是启用状态
        if (team.getStatus() != SysTeam.TeamStatus.active) {
            throw new BusinessException("只能向启用状态的团队添加成员");
        }

        TeamMember.MemberRole role = TeamMember.MemberRole.valueOf(request.getMemberRole());
        List<Map<String, Object>> addedMembers = new ArrayList<>();

        for (Long userId : request.getUserIds()) {
            // 校验用户存在
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new BusinessException("所选用户不存在或已被删除, userId: " + userId));

            // 检查用户是否已在其他团队
            List<TeamMember> existingMemberships = teamMemberRepository.findByUserIdAndStatus(userId, TeamMember.TeamMemberStatus.active);
            if (!existingMemberships.isEmpty()) {
                // 提示用户已在其他团队
                TeamMember existing = existingMemberships.get(0);
                SysTeam existingTeam = teamRepository.findById(existing.getTeamId()).orElse(null);
                String existingTeamName = existingTeam != null ? existingTeam.getTeamName() : "未知团队";
                throw new BusinessException("该用户已在" + existingTeamName + "团队中，请先移除或确认兼职");
            }

            // 检查是否已是本团队成员
            Optional<TeamMember> existingInTeam = teamMemberRepository.findByTeamIdAndUserIdAndStatus(
                    team.getId(), userId, TeamMember.TeamMemberStatus.active);
            if (existingInTeam.isPresent()) {
                throw new BusinessException("用户已是本团队成员");
            }

            TeamMember member = new TeamMember();
            member.setTeamId(team.getId());
            member.setUserId(userId);
            member.setMemberRole(role);
            member.setIsLeader(request.getIsLeader() != null ? request.getIsLeader() : false);
            member.setIsPrimary(true);
            member.setJoinDate(LocalDate.now());
            member.setWorkStatus(TeamMember.WorkStatus.active);
            member.setStatus(TeamMember.TeamMemberStatus.active);
            teamMemberRepository.save(member);

            Map<String, Object> memberInfo = new HashMap<>();
            memberInfo.put("userId", userId);
            memberInfo.put("userName", user.getUserName());
            memberInfo.put("memberRole", role.name());
            addedMembers.add(memberInfo);
        }

        log.info("团队成员添加成功: teamId={}, 添加{}人, 操作人: {}", teamId, addedMembers.size(), currentUserId);
        Map<String, Object> result = new HashMap<>();
        result.put("addedCount", addedMembers.size());
        result.put("members", addedMembers);
        return ApiResponse.success("成员添加成功", result);
    }

    /**
     * 移除团队成员
     * 对应需求：团队成员管理 - 2.3 成员移除
     * 规则：移除前需二次确认、移除后成员名下客户需处理、不能移除团队中最后一名主管
     */
    @Transactional
    public ApiResponse<Map<String, Object>> removeTeamMember(String teamId, Long userId, String customerHandleType, Long targetMemberId) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("团队不存在: " + teamId));

        TeamMember member = teamMemberRepository.findByTeamIdAndUserIdAndStatus(
                        team.getId(), userId, TeamMember.TeamMemberStatus.active)
                .orElseThrow(() -> new BusinessException("该成员不在团队中"));

        // 如果是主管，检查是否是最后一名主管
        if (member.getMemberRole() == TeamMember.MemberRole.supervisor) {
            long supervisorCount = teamMemberRepository.countByTeamIdAndMemberRoleAndStatus(
                    team.getId(), TeamMember.MemberRole.supervisor, TeamMember.TeamMemberStatus.active);
            if (supervisorCount <= 1) {
                throw new BusinessException("团队必须至少有一名主管，请先分配其他主管");
            }
        }

        // 更新成员状态
        member.setStatus(TeamMember.TeamMemberStatus.left);
        member.setLeaveDate(LocalDate.now());
        member.setLeaveReason("被移除");
        teamMemberRepository.save(member);

        // 处理成员名下客户（模拟处理逻辑）
        Map<String, Object> customerResult = new HashMap<>();
        if ("transfer".equals(customerHandleType) && targetMemberId != null) {
            // 转移给其他成员
            customerResult.put("handleType", "transfer");
            customerResult.put("targetMemberId", targetMemberId);
            customerResult.put("transferredCount", 0); // 实际业务中查询并转移客户
            log.info("成员移除，客户转移: teamId={}, userId={}, targetMemberId={}", teamId, userId, targetMemberId);
        } else {
            // 退回公共池
            customerResult.put("handleType", "pool");
            customerResult.put("returnedCount", 0); // 实际业务中查询并退回客户
            log.info("成员移除，客户退回公共池: teamId={}, userId={}", teamId, userId);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("removedUserId", userId);
        result.put("customerHandling", customerResult);
        return ApiResponse.success("成员移除成功", result);
    }

    /**
     * 变更成员角色
     * 对应需求：团队成员管理 - 2.4 成员角色分配
     * 规则：每个团队至少有一名主管
     */
    @Transactional
    public ApiResponse<Map<String, Object>> changeMemberRole(String teamId, Long userId, MemberRoleRequest request) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("团队不存在: " + teamId));

        TeamMember member = teamMemberRepository.findByTeamIdAndUserIdAndStatus(
                        team.getId(), userId, TeamMember.TeamMemberStatus.active)
                .orElseThrow(() -> new BusinessException("该成员不在团队中"));

        TeamMember.MemberRole newRole = TeamMember.MemberRole.valueOf(request.getMemberRole());
        TeamMember.MemberRole oldRole = member.getMemberRole();

        // 如果从主管降为其他角色，检查是否是最后一名主管
        if (oldRole == TeamMember.MemberRole.supervisor && newRole != TeamMember.MemberRole.supervisor) {
            long supervisorCount = teamMemberRepository.countByTeamIdAndMemberRoleAndStatus(
                    team.getId(), TeamMember.MemberRole.supervisor, TeamMember.TeamMemberStatus.active);
            if (supervisorCount <= 1) {
                throw new BusinessException("团队必须至少有一名主管，请先分配其他主管");
            }
        }

        String oldRoleName = oldRole.name();
        member.setMemberRole(newRole);
        // 主管角色自动设为负责人
        if (newRole == TeamMember.MemberRole.supervisor) {
            member.setIsLeader(true);
        }
        teamMemberRepository.save(member);

        log.info("成员角色变更: teamId={}, userId={}, {} -> {}", teamId, userId, oldRoleName, newRole.name());

        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("oldRole", oldRoleName);
        result.put("newRole", newRole.name());
        return ApiResponse.success("角色变更成功", result);
    }

    /**
     * 变更成员工作状态
     * 对应需求：团队成员管理 - 2.5 成员状态管理
     * 规则：在职-正常参与、休假-保留资格暂停任务、离职-自动回收客户解除关联
     */
    @Transactional
    public ApiResponse<Map<String, Object>> changeMemberWorkStatus(String teamId, Long userId, MemberStatusRequest request) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("团队不存在: " + teamId));

        TeamMember member = teamMemberRepository.findByTeamIdAndUserIdAndStatus(
                        team.getId(), userId, TeamMember.TeamMemberStatus.active)
                .orElseThrow(() -> new BusinessException("该成员不在团队中"));

        TeamMember.WorkStatus newWorkStatus = TeamMember.WorkStatus.valueOf(request.getWorkStatus());
        Map<String, Object> customerResult = new HashMap<>();

        switch (newWorkStatus) {
            case active:
                // 在职：正常参与团队工作
                member.setWorkStatus(TeamMember.WorkStatus.active);
                break;

            case vacation:
                // 休假：保留团队资格，暂停任务分配
                member.setWorkStatus(TeamMember.WorkStatus.vacation);
                break;

            case resigned:
                // 离职：需确认回收客户，自动回收名下客户到公共池，解除团队关联
                if (request.getConfirmRecallCustomers() == null || !request.getConfirmRecallCustomers()) {
                    throw new BusinessException("离职操作需确认客户处理方式");
                }

                // 如果是主管，检查是否是最后一名主管
                if (member.getMemberRole() == TeamMember.MemberRole.supervisor) {
                    long supervisorCount = teamMemberRepository.countByTeamIdAndMemberRoleAndStatus(
                            team.getId(), TeamMember.MemberRole.supervisor, TeamMember.TeamMemberStatus.active);
                    if (supervisorCount <= 1) {
                        throw new BusinessException("团队必须至少有一名主管，请先分配其他主管");
                    }
                }

                member.setWorkStatus(TeamMember.WorkStatus.resigned);
                member.setStatus(TeamMember.TeamMemberStatus.left);
                member.setLeaveDate(LocalDate.now());
                member.setLeaveReason("离职");

                // 处理客户回收
                if ("transfer".equals(request.getCustomerHandleType()) && request.getTargetMemberId() != null) {
                    customerResult.put("handleType", "transfer");
                    customerResult.put("targetMemberId", request.getTargetMemberId());
                    customerResult.put("transferredCount", 0);
                } else {
                    customerResult.put("handleType", "pool");
                    customerResult.put("returnedCount", 0);
                }
                break;
        }

        teamMemberRepository.save(member);
        log.info("成员状态变更: teamId={}, userId={}, workStatus={}", teamId, userId, newWorkStatus);

        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("workStatus", newWorkStatus.name());
        if (!customerResult.isEmpty()) {
            result.put("customerHandling", customerResult);
        }
        return ApiResponse.success("状态变更成功", result);
    }

    /**
     * 获取成员详情（含客户分布统计）
     * 对应需求：团队成员管理 - 2.6 成员详情查看
     */
    public ApiResponse<Map<String, Object>> getMemberDetail(String teamId, Long userId) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("团队不存在: " + teamId));

        TeamMember member = teamMemberRepository.findByTeamIdAndUserIdAndStatus(
                        team.getId(), userId, TeamMember.TeamMemberStatus.active)
                .orElseThrow(() -> new BusinessException("该成员不在团队中"));

        Map<String, Object> result = new HashMap<>();
        result.put("id", member.getId());
        result.put("userId", member.getUserId());
        result.put("memberRole", member.getMemberRole().name());
        result.put("workStatus", member.getWorkStatus().name());
        result.put("isLeader", member.getIsLeader());
        result.put("joinDate", member.getJoinDate());

        // 关联用户详细信息
        userRepository.findById(userId).ifPresent(user -> {
            result.put("userName", user.getUserName());
            result.put("employeeNo", user.getEmployeeNo());
            result.put("mobile", user.getMobile());
            result.put("email", user.getEmail());
            result.put("avatar", user.getAvatar());
            result.put("lastLoginAt", user.getLastLoginAt());
            result.put("orgId", user.getOrgId());
        });

        // 客户分布统计（模拟数据，实际应查询客户表）
        Map<String, Object> customerStats = new HashMap<>();
        customerStats.put("totalCustomers", 0);
        customerStats.put("strongCustomers", 0);      // 强烈
        customerStats.put("cultivatingCustomers", 0);   // 培育
        customerStats.put("noIntentionCustomers", 0);   // 无意向
        customerStats.put("lostCustomers", 0);          // 流失
        customerStats.put("protectedCustomers", 0);     // 保护期客户
        customerStats.put("warningCustomers", 0);       // 预警客户（距退回日期≤7天）
        result.put("customerStats", customerStats);

        return ApiResponse.success(result);
    }

    /**
     * 获取所有机构列表（用于下拉选择）
     */
    public ApiResponse<List<Map<String, Object>>> getOrganizations() {
        List<Organization> orgs = organizationRepository.findByStatus(Organization.OrgStatus.active);
        List<Map<String, Object>> result = orgs.stream().map(org -> {
            Map<String, Object> map = new HashMap<>();
            map.put("orgId", org.getOrgId());
            map.put("orgName", org.getOrgName());
            map.put("orgCode", org.getOrgCode());
            map.put("orgType", org.getOrgType());
            return map;
        }).toList();
        return ApiResponse.success(result);
    }

    /**
     * 获取可添加的用户列表（用于成员添加下拉选择）
     */
    public ApiResponse<List<Map<String, Object>>> getAvailableUsers(String keyword) {
        Pageable pageable = PageRequest.of(0, 50);
        Page<User> userPage;
        if (keyword != null && !keyword.isEmpty()) {
            userPage = userRepository.searchByKeyword(keyword, pageable);
        } else {
            userPage = userRepository.findByStatus(User.UserStatus.active, pageable);
        }

        List<Map<String, Object>> result = userPage.getContent().stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("userId", user.getUserId());
            map.put("userName", user.getUserName());
            map.put("employeeNo", user.getEmployeeNo());
            map.put("mobile", user.getMobile());
            map.put("orgId", user.getOrgId());
            return map;
        }).toList();
        return ApiResponse.success(result);
    }

    // ==================== 私有方法 ====================

    /**
     * 团队实体转Map（包含关联信息）
     */
    private Map<String, Object> toTeamMap(SysTeam team) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", team.getId());
        map.put("teamId", team.getTeamId());
        map.put("teamCode", team.getTeamCode());
        map.put("teamName", team.getTeamName());
        map.put("teamType", team.getTeamType());
        map.put("orgId", team.getOrgId());
        map.put("leaderId", team.getLeaderId());
        map.put("description", team.getDescription());
        map.put("dutyDescription", team.getDutyDescription());
        map.put("businessScope", team.getBusinessScope());
        map.put("workGoal", team.getWorkGoal());
        map.put("maxMembers", team.getMaxMembers());
        map.put("status", team.getStatus().name());
        map.put("createdAt", team.getCreatedAt());
        map.put("updatedAt", team.getUpdatedAt());

        // 成员数量
        long memberCount = teamMemberRepository.countByTeamIdAndStatus(team.getId(), TeamMember.TeamMemberStatus.active);
        map.put("memberCount", memberCount);

        // 机构名称
        organizationRepository.findByOrgId(team.getOrgId()).ifPresent(org -> {
            map.put("orgName", org.getOrgName());
        });

        // 负责人名称
        userRepository.findByUserId(team.getLeaderId()).ifPresent(user -> {
            map.put("leaderName", user.getUserName());
        });

        return map;
    }
}
