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
@Table(name = "biz_tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_no", nullable = false, unique = true, length = 50)
    private String taskNo;

    @Column(name = "task_title", nullable = false, length = 200)
    private String taskTitle;

    @Column(name = "task_desc", columnDefinition = "TEXT")
    private String taskDesc;

    @Column(name = "task_type", length = 30)
    private String taskType;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", length = 10)
    private TaskPriority priority = TaskPriority.medium;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private TaskStatus status = TaskStatus.pending;

    @Column(name = "assignee_id", length = 50)
    private String assigneeId;

    @Column(name = "assigner_id", length = 50)
    private String assignerId;

    @Column(name = "org_id", length = 50)
    private String orgId;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum TaskPriority { high, medium, low }
    public enum TaskStatus { pending, in_progress, completed, cancelled }
}
