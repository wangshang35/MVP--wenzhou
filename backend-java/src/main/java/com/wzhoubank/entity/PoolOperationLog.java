package com.wzhoubank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "biz_pool_operation_log")
public class PoolOperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "customer_no", nullable = false, length = 50)
    private String customerNo;

    @Column(name = "customer_name", length = 200)
    private String customerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false, length = 20)
    private OperationType operationType;

    @Column(name = "operator_id", length = 50)
    private String operatorId;

    @Column(name = "operator_name", length = 100)
    private String operatorName;

    @Column(name = "original_manager_id", length = 50)
    private String originalManagerId;

    @Column(name = "original_manager_name", length = 100)
    private String originalManagerName;

    @Column(name = "target_manager_id", length = 50)
    private String targetManagerId;

    @Column(name = "target_manager_name", length = 100)
    private String targetManagerName;

    @Column(name = "remark", length = 500)
    private String remark;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum OperationType {
        CLAIM,
        FORCE_RETURN,
        REASSIGN,
        AUTO_RETURN,
        PROTECTION_RELEASE,
        RESIGN_RETURN,
        STATUS_CHANGE
    }
}
