package com.wzhoubank.repository;

import com.wzhoubank.entity.FormTemplateVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormTemplateVersionRepository extends JpaRepository<FormTemplateVersion, Long> {

    List<FormTemplateVersion> findByTemplateIdOrderByVersionDesc(Long templateId);

    List<FormTemplateVersion> findByTemplateIdAndVersion(Long templateId, Integer version);
}
