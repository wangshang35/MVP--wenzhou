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
@Table(name = "biz_form_template_versions")
public class FormTemplateVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "template_id", nullable = false)
    private Long templateId;

    @Column(name = "template_code", length = 50)
    private String templateCode;

    @Column(name = "template_name", length = 200)
    private String templateName;

    @Column(name = "category", length = 50)
    private String category;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "fields", nullable = false, columnDefinition = "JSON")
    private String fields;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Enumerated(EnumType.STRING)
    @Column(name = "layout", length = 10)
    private FormTemplate.TemplateLayout layout = FormTemplate.TemplateLayout.single_col;

    @Column(name = "prefill_mapping", columnDefinition = "JSON")
    private String prefillMapping;

    @Column(name = "change_log", length = 500)
    private String changeLog;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
