package com.wzhoubank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sys_teams")
public class SysTeam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_id", nullable = false, unique = true, length = 50)
    private String teamId;

    @Column(name = "team_code", nullable = false, unique = true, length = 50)
    private String teamCode;

    @Column(name = "team_name", nullable = false, length = 200)
    private String teamName;

    @Column(name = "team_type", length = 30)
    private String teamType;

    @Column(name = "org_id", length = 50)
    private String orgId;

    @Column(name = "leader_id", length = 50)
    private String leaderId;

    @Column(name = "description", length = 2000)
    private String description;

    /** 团队职责描述 */
    @Column(name = "duty_description", length = 2000)
    private String dutyDescription;

    /** 业务范围，存储权限ID列表，逗号分隔 */
    @Column(name = "business_scope", length = 500)
    private String businessScope;

    /** 工作目标 */
    @Column(name = "work_goal", length = 1000)
    private String workGoal;

    @Column(name = "max_members")
    private Integer maxMembers = 50;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private TeamStatus status = TeamStatus.active;

    @Column(name = "dissolve_date")
    private LocalDateTime dissolveDate;

    @Column(name = "dissolve_reason", length = 500)
    private String dissolveReason;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum TeamStatus { active, inactive, dissolved }
}
