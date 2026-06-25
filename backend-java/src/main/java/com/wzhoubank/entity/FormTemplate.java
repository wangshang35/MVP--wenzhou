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
@Table(name = "biz_form_templates")
public class FormTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "template_code", nullable = false, unique = true, length = 50)
    private String templateCode;

    @Column(name = "template_name", nullable = false, length = 200)
    private String templateName;

    @Column(name = "category", length = 50)
    private String category;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "fields", nullable = false, columnDefinition = "JSON")
    private String fields;

    @Column(name = "version")
    private Integer version = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private TemplateStatus status = TemplateStatus.draft;

    @Enumerated(EnumType.STRING)
    @Column(name = "layout", length = 20)
    private TemplateLayout layout = TemplateLayout.single_col;

    @Column(name = "prefill_mapping", columnDefinition = "JSON")
    private String prefillMapping;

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

    public enum TemplateStatus { draft, published, archived }
    public enum TemplateLayout { single_col, double_col }
}
