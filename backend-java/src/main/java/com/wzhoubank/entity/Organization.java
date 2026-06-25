package com.wzhoubank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sys_organizations")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "org_id", nullable = false, unique = true, length = 50)
    private String orgId;

    @Column(name = "org_code", nullable = false, unique = true, length = 50)
    private String orgCode;

    @Column(name = "org_name", nullable = false, length = 200)
    private String orgName;

    @Column(name = "org_type", length = 30)
    private String orgType;

    @Column(name = "org_level")
    private Integer orgLevel = 1;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "parent_path", length = 500)
    private String parentPath;

    @Column(name = "level")
    private Integer level = 1;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "leader_user_id", length = 50)
    private String leaderUserId;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "contact_email", length = 100)
    private String contactEmail;

    @Column(name = "province", length = 50)
    private String province;

    @Column(name = "city", length = 50)
    private String city;

    @Column(name = "district", length = 50)
    private String district;

    @Column(name = "detail_address", length = 500)
    private String detailAddress;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "is_virtual")
    private Boolean isVirtual = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private OrgStatus status = OrgStatus.active;

    @Column(name = "establish_date")
    private LocalDate establishDate;

    @Column(name = "abolish_date")
    private LocalDate abolishDate;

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

    public enum OrgStatus { active, inactive, abolished }
}
