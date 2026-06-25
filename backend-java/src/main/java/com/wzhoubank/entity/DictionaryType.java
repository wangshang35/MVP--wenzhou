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
@Table(name = "sys_dictionary_types")
public class DictionaryType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dict_type_code", nullable = false, unique = true, length = 50)
    private String dictTypeCode;

    @Column(name = "dict_type_name", nullable = false, length = 100)
    private String dictTypeName;

    @Column(name = "is_tree")
    private Boolean isTree = false;

    @Column(name = "parent_type_id")
    private Long parentTypeId;

    @Column(name = "code_prefix", length = 20)
    private String codePrefix;

    @Column(name = "code_length")
    private Integer codeLength = 4;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private DictTypeStatus status = DictTypeStatus.active;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum DictTypeStatus { active, inactive }
}
