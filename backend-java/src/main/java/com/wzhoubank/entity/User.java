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
@Table(name = "sys_users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true, length = 50)
    private String userId;

    @Column(name = "employee_no", unique = true, length = 30)
    private String employeeNo;

    @Column(name = "user_name", nullable = false, length = 100)
    private String userName;

    @Column(name = "password", nullable = false, length = 200)
    private String password;

    @Column(name = "salt", length = 50)
    private String salt;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "mobile", length = 20)
    private String mobile;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    private Gender gender = Gender.unknown;

    @Column(name = "birth_date")
    private java.time.LocalDate birthDate;

    @Column(name = "avatar", length = 500)
    private String avatar;

    @Column(name = "org_id", length = 50)
    private String orgId;

    @Column(name = "team_id", length = 50)
    private String teamId;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", length = 15)
    private UserType userType = UserType.internal;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private UserStatus status = UserStatus.active;

    @Column(name = "lock_reason", length = 500)
    private String lockReason;

    @Column(name = "locked_at")
    private LocalDateTime lockedAt;

    @Column(name = "login_attempts")
    private Integer loginAttempts = 0;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "last_login_ip", length = 50)
    private String lastLoginIp;

    @Column(name = "last_login_device", length = 200)
    private String lastLoginDevice;

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    @Column(name = "password_expire_at")
    private LocalDateTime passwordExpireAt;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Gender { male, female, unknown }
    public enum UserType { internal, external, system }
    public enum UserStatus { active, inactive, locked, expired, deleted }
}
