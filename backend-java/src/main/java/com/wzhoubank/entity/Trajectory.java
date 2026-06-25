package com.wzhoubank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "biz_trajectories")
public class Trajectory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "manager_id", nullable = false, length = 50)
    private String managerId;

    @Column(name = "longitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "accuracy", precision = 10, scale = 2)
    private BigDecimal accuracy;

    @Column(name = "altitude", precision = 10, scale = 2)
    private BigDecimal altitude;

    @Column(name = "speed", precision = 10, scale = 2)
    private BigDecimal speed;

    @Column(name = "heading", precision = 10, scale = 2)
    private BigDecimal heading;

    @Column(name = "report_time", nullable = false)
    private LocalDateTime reportTime;

    @Column(name = "is_anomaly")
    private Boolean isAnomaly = false;

    @Column(name = "anomaly_type", length = 30)
    private String anomalyType;

    @Enumerated(EnumType.STRING)
    @Column(name = "anomaly_level", length = 10)
    private AnomalyLevel anomalyLevel;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum AnomalyLevel { low, medium, high }
}
