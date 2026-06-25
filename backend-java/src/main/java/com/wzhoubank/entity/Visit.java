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
@Table(name = "biz_visits")
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "visit_no", nullable = false, unique = true, length = 50)
    private String visitNo;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "manager_id", nullable = false, length = 50)
    private String managerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "visit_method", nullable = false, length = 20)
    private VisitMethod visitMethod = VisitMethod.onsite;

    @Enumerated(EnumType.STRING)
    @Column(name = "visit_goal", nullable = false, length = 30)
    private VisitGoal visitGoal = VisitGoal.marketing;

    @Enumerated(EnumType.STRING)
    @Column(name = "visit_type", length = 15)
    private VisitType visitType = VisitType.text;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "customer_intention", nullable = false, length = 20)
    private Customer.CustomerIntention customerIntention = Customer.CustomerIntention.cultivating;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "location_accuracy", precision = 10, scale = 2)
    private BigDecimal locationAccuracy;

    @Column(name = "photos", length = 2000)
    private String photos;

    @Column(name = "audio_url", length = 500)
    private String audioUrl;

    @Column(name = "audio_duration")
    private Integer audioDuration;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private VisitStatus status = VisitStatus.intention;

    @Column(name = "visit_date")
    private LocalDate visitDate;

    @Column(name = "visit_time")
    private LocalDateTime visitTime;

    @Column(name = "next_visit_date")
    private LocalDate nextVisitDate;

    @Column(name = "reminder_note", length = 500)
    private String reminderNote;

    @Column(name = "reminder_time")
    private LocalDateTime reminderTime;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum VisitType { text, audio }
    public enum VisitStatus { intention, follow_up, completed, cancelled }
    public enum VisitMethod { onsite, phone, online }
    public enum VisitGoal { marketing, daily_follow_up, other }
}
