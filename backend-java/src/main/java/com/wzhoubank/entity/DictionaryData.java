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
@Table(name = "sys_dictionary_data")
public class DictionaryData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dict_type_code", nullable = false, length = 50)
    private String dictTypeCode;

    @Column(name = "dict_code", nullable = false, length = 100)
    private String dictCode;

    @Column(name = "dict_value", nullable = false, length = 500)
    private String dictValue;

    @Column(name = "parent_dict_code", length = 100)
    private String parentDictCode;

    @Column(name = "level")
    private Integer level = 1;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "is_default")
    private Boolean isDefault = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private DictDataStatus status = DictDataStatus.active;

    @Column(name = "attributes", columnDefinition = "JSON")
    private String attributes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum DictDataStatus { active, inactive }
}
