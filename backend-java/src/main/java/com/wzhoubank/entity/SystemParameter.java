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
@Table(name = "sys_parameters")
public class SystemParameter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "param_code", nullable = false, unique = true, length = 100)
    private String paramCode;

    @Column(name = "param_name", nullable = false, length = 200)
    private String paramName;

    @Column(name = "param_value", columnDefinition = "TEXT")
    private String paramValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "param_type", length = 15)
    private ParamType paramType = ParamType.string;

    @Column(name = "param_category", length = 50)
    private String paramCategory;

    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;

    @Column(name = "is_secret")
    private Boolean isSecret = false;

    @Column(name = "is_system")
    private Boolean isSystem = false;

    @Column(name = "version")
    private Integer version = 1;

    @Column(name = "effective_date")
    private LocalDateTime effectiveDate;

    @Column(name = "expire_date")
    private LocalDateTime expireDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private ParamStatus status = ParamStatus.active;

    @Column(name = "valid_values", columnDefinition = "TEXT")
    private String validValues;

    @Column(name = "value_min", precision = 20, scale = 6)
    private java.math.BigDecimal valueMin;

    @Column(name = "value_max", precision = 20, scale = 6)
    private java.math.BigDecimal valueMax;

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

    public enum ParamType { string, number, bool, date, json, xml }
    public enum ParamStatus { active, inactive }
}
