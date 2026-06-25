package com.wzhoubank.repository;

import com.wzhoubank.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    List<TeamMember> findByTeamId(Long teamId);

    List<TeamMember> findByUserId(Long userId);

    List<TeamMember> findByTeamIdAndStatus(Long teamId, TeamMember.TeamMemberStatus status);

    /** 查询团队中指定角色的活跃成员 */
    List<TeamMember> findByTeamIdAndMemberRoleAndStatus(Long teamId, TeamMember.MemberRole memberRole, TeamMember.TeamMemberStatus status);

    /** 查询团队中指定工作状态的活跃成员 */
    List<TeamMember> findByTeamIdAndWorkStatusAndStatus(Long teamId, TeamMember.WorkStatus workStatus, TeamMember.TeamMemberStatus status);

    /** 查询用户在指定团队的活跃成员记录 */
    Optional<TeamMember> findByTeamIdAndUserIdAndStatus(Long teamId, Long userId, TeamMember.TeamMemberStatus status);

    /** 查询用户所有活跃的团队成员记录（用于判断是否已在其他团队） */
    List<TeamMember> findByUserIdAndStatus(Long userId, TeamMember.TeamMemberStatus status);

    /** 统计团队活跃成员数 */
    long countByTeamIdAndStatus(Long teamId, TeamMember.TeamMemberStatus status);

    /** 统计团队中指定角色的活跃成员数（用于确保至少一名主管） */
    long countByTeamIdAndMemberRoleAndStatus(Long teamId, TeamMember.MemberRole memberRole, TeamMember.TeamMemberStatus status);

    /** 查询团队活跃成员，按加入日期排序 */
    @Query("SELECT m FROM TeamMember m WHERE m.teamId = :teamId AND m.status = 'active' ORDER BY m.joinDate DESC")
    List<TeamMember> findActiveMembersByTeamIdOrderByJoinDate(@Param("teamId") Long teamId);

    /** 查询团队活跃成员列表（含用户最近登录时间排序） */
    @Query("SELECT m FROM TeamMember m WHERE m.teamId = :teamId AND m.status = 'active'")
    List<TeamMember> findActiveMembersByTeamId(@Param("teamId") Long teamId);
}
