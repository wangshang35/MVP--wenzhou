package com.wzhoubank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sys_team_members")
public class TeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_id", nullable = false)
    private Long teamId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "team_role_id")
    private Long teamRoleId;

    /** 成员角色：supervisor(主管)/manager(客户经理)/assistant(助理) */
    @Enumerated(EnumType.STRING)
    @Column(name = "member_role", length = 20)
    private MemberRole memberRole = MemberRole.manager;

    @Column(name = "is_leader")
    private Boolean isLeader = false;

    @Column(name = "is_primary")
    private Boolean isPrimary = false;

    @Column(name = "join_date")
    private LocalDate joinDate;

    @Column(name = "leave_date")
    private LocalDate leaveDate;

    @Column(name = "leave_reason", length = 500)
    private String leaveReason;

    /** 成员工作状态：active(在职)/vacation(休假)/resigned(离职) */
    @Enumerated(EnumType.STRING)
    @Column(name = "work_status", length = 15)
    private WorkStatus workStatus = WorkStatus.active;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private TeamMemberStatus status = TeamMemberStatus.active;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** 成员角色枚举 */
    public enum MemberRole { supervisor, manager, assistant }

    /** 成员工作状态枚举 */
    public enum WorkStatus { active, vacation, resigned }

    public enum TeamMemberStatus { active, inactive, left }
}
