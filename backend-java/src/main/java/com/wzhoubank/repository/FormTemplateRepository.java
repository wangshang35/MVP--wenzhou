package com.wzhoubank.repository;

import com.wzhoubank.entity.FormTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FormTemplateRepository extends JpaRepository<FormTemplate, Long> {

    Optional<FormTemplate> findByTemplateCode(String templateCode);

    Page<FormTemplate> findByCategory(String category, Pageable pageable);

    Page<FormTemplate> findByStatus(FormTemplate.TemplateStatus status, Pageable pageable);

    boolean existsByTemplateCode(String templateCode);

    @Modifying
    @Query(value = "ALTER TABLE biz_form_templates MODIFY COLUMN layout VARCHAR(20)", nativeQuery = true)
    void fixLayoutColumn();
}
