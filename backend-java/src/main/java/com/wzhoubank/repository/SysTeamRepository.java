package com.wzhoubank.repository;

import com.wzhoubank.entity.SysTeam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SysTeamRepository extends JpaRepository<SysTeam, Long> {

    Optional<SysTeam> findByTeamId(String teamId);

    Optional<SysTeam> findByTeamCode(String teamCode);

    Page<SysTeam> findByStatus(SysTeam.TeamStatus status, Pageable pageable);

    Page<SysTeam> findByOrgId(String orgId, Pageable pageable);

    /** 按机构+状态组合查询 */
    Page<SysTeam> findByOrgIdAndStatus(String orgId, SysTeam.TeamStatus status, Pageable pageable);

    boolean existsByTeamCode(String teamCode);

    /** 同一机构内团队名称是否重复 */
    boolean existsByTeamNameAndOrgId(String teamName, String orgId);

    /** 同一机构内团队名称是否重复（排除指定teamId） */
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END FROM SysTeam t WHERE t.teamName = :teamName AND t.orgId = :orgId AND t.teamId <> :excludeTeamId")
    boolean existsByTeamNameAndOrgIdExcluding(@Param("teamName") String teamName, @Param("orgId") String orgId, @Param("excludeTeamId") String excludeTeamId);

    /** 按团队名称模糊搜索 */
    Page<SysTeam> findByTeamNameContaining(String teamName, Pageable pageable);

    /** 按团队名称+状态查询 */
    Page<SysTeam> findByTeamNameContainingAndStatus(String teamName, SysTeam.TeamStatus status, Pageable pageable);

    /** 按机构+团队名称查询 */
    Page<SysTeam> findByOrgIdAndTeamNameContaining(String orgId, String teamName, Pageable pageable);

    /** 综合查询：机构+状态+名称 */
    Page<SysTeam> findByOrgIdAndStatusAndTeamNameContaining(String orgId, SysTeam.TeamStatus status, String teamName, Pageable pageable);

    /** 查询所有未解散的团队 */
    @Query("SELECT t FROM SysTeam t WHERE t.status <> 'dissolved'")
    Page<SysTeam> findAllNotDissolved(Pageable pageable);

    /** 按负责人ID查询团队 */
    List<SysTeam> findByLeaderId(String leaderId);
}
