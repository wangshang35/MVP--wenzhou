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
@Table(name = "biz_pool_return_rule")
public class PoolReturnRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rule_name", nullable = false, length = 100)
    private String ruleName;

    @Column(name = "rule_code", nullable = false, unique = true, length = 50)
    private String ruleCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_type", nullable = false, length = 30)
    private ConditionType conditionType;

    @Column(name = "condition_operator", nullable = false, length = 10)
    private String conditionOperator;

    @Column(name = "condition_value", nullable = false)
    private Integer conditionValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "logic_operator", length = 10)
    private LogicOperator logicOperator;

    @Column(name = "priority", nullable = false)
    private Integer priority;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    @Column(name = "warning_days")
    private Integer warningDays;

    @Column(name = "warning_in_app")
    private Boolean warningInApp = true;

    @Column(name = "warning_sms")
    private Boolean warningSms = false;

    @Column(name = "warning_remedial")
    private Boolean warningRemedial = true;

    @Column(name = "exempt_strong_intention")
    private Boolean exemptStrongIntention = false;

    @Column(name = "accelerate_for_none_intention")
    private Boolean accelerateForNoneIntention = false;

    @Column(name = "accelerate_days")
    private Integer accelerateDays;

    @Column(name = "immediate_for_lost")
    private Boolean immediateForLost = false;

    @Column(name = "protection_days")
    private Integer protectionDays;

    @Column(name = "protection_extension_days")
    private Integer protectionExtensionDays;

    @Column(name = "strong_intention_extension_days")
    private Integer strongIntentionExtensionDays;

    @Column(name = "protection_max_days")
    private Integer protectionMaxDays;

    @Column(name = "cooling_days")
    private Integer coolingDays;

    @Column(name = "description", length = 500)
    private String description;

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

    public enum ConditionType {
        NO_VISIT,
        NO_STATUS_UPDATE,
        INTENTION_LOST,
        PROTECTION_EXPIRED,
        COMPOUND
    }

    public enum LogicOperator {
        AND,
        OR
    }
}
