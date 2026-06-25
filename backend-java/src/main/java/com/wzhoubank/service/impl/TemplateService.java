package com.wzhoubank.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wzhoubank.dto.request.FilingRecordCreateRequest;
import com.wzhoubank.dto.request.TemplateCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.entity.FilingRecord;
import com.wzhoubank.entity.FormTemplate;
import com.wzhoubank.entity.FormTemplateVersion;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.FilingRecordRepository;
import com.wzhoubank.repository.FormTemplateRepository;
import com.wzhoubank.repository.FormTemplateVersionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TemplateService {

    private final FormTemplateRepository templateRepository;
    private final FormTemplateVersionRepository versionRepository;
    private final FilingRecordRepository filingRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ApiResponse<PageResponse<Map<String, Object>>> getTemplates(int page, int pageSize, String category) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<FormTemplate> templatePage;

        if (category != null && !category.isEmpty()) {
            templatePage = templateRepository.findByCategory(category, pageable);
        } else {
            templatePage = templateRepository.findAll(pageable);
        }

        List<Map<String, Object>> items = templatePage.getContent().stream().map(this::toTemplateMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, templatePage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<Map<String, Object>> getTemplateById(Long id) {
        FormTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("模板不存在: " + id));
        return ApiResponse.success(toTemplateMap(template));
    }

    public ApiResponse<Map<String, Object>> getTemplateByCode(String code) {
        FormTemplate template = templateRepository.findByTemplateCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("模板不存在: " + code));
        return ApiResponse.success(toTemplateMap(template));
    }

    public ApiResponse<List<String>> getCategories() {
        return ApiResponse.success(List.of("customer_filing", "loan_application", "visit_record", "other"));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createTemplate(TemplateCreateRequest request, String currentUserId) {
        if (templateRepository.existsByTemplateCode(request.getTemplateCode())) {
            throw new BusinessException("模板编码已存在: " + request.getTemplateCode());
        }

        FormTemplate template = new FormTemplate();
        template.setTemplateCode(request.getTemplateCode());
        template.setTemplateName(request.getTemplateName());
        template.setCategory(request.getCategory());
        template.setDescription(request.getDescription());
        try {
            template.setFields(request.getFields() != null ? objectMapper.writeValueAsString(request.getFields()) : "[]");
            template.setPrefillMapping(request.getPrefillMapping() != null ? objectMapper.writeValueAsString(request.getPrefillMapping()) : "{}");
        } catch (JsonProcessingException e) {
            throw new BusinessException("JSON序列化失败");
        }
        if (request.getLayout() != null) template.setLayout(FormTemplate.TemplateLayout.valueOf(request.getLayout() + "_col"));
        template.setCreatedBy(currentUserId);
        template.setUpdatedBy(currentUserId);

        template = templateRepository.save(template);
        log.info("Template created: {}", template.getTemplateCode());
        return ApiResponse.created(toTemplateMap(template));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateTemplate(Long id, TemplateCreateRequest request, String currentUserId) {
        FormTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("模板不存在: " + id));

        if (request.getTemplateName() != null) template.setTemplateName(request.getTemplateName());
        if (request.getDescription() != null) template.setDescription(request.getDescription());
        if (request.getFields() != null) {
            try {
                template.setFields(objectMapper.writeValueAsString(request.getFields()));
            } catch (JsonProcessingException e) {
                throw new BusinessException("JSON序列化失败");
            }
        }
        if (request.getPrefillMapping() != null) {
            try {
                template.setPrefillMapping(objectMapper.writeValueAsString(request.getPrefillMapping()));
            } catch (JsonProcessingException e) {
                throw new BusinessException("JSON序列化失败");
            }
        }
        template.setUpdatedBy(currentUserId);

        template = templateRepository.save(template);
        return ApiResponse.success(toTemplateMap(template));
    }

    @Transactional
    public ApiResponse<Void> deleteTemplate(Long id) {
        FormTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("模板不存在: " + id));
        template.setStatus(FormTemplate.TemplateStatus.archived);
        templateRepository.save(template);
        return ApiResponse.success("删除成功", null);
    }

    @Transactional
    public ApiResponse<Map<String, Object>> publishTemplate(Long id, String changeLog, String currentUserId) {
        FormTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("模板不存在: " + id));

        FormTemplateVersion version = new FormTemplateVersion();
        version.setTemplateId(template.getId());
        version.setTemplateCode(template.getTemplateCode());
        version.setTemplateName(template.getTemplateName());
        version.setCategory(template.getCategory());
        version.setDescription(template.getDescription());
        version.setFields(template.getFields());
        version.setVersion(template.getVersion());
        version.setLayout(template.getLayout());
        version.setPrefillMapping(template.getPrefillMapping());
        version.setChangeLog(changeLog);
        versionRepository.save(version);

        template.setVersion(template.getVersion() + 1);
        template.setStatus(FormTemplate.TemplateStatus.published);
        template.setUpdatedBy(currentUserId);
        templateRepository.save(template);

        log.info("Template published: {} v{}", template.getTemplateCode(), template.getVersion());
        return ApiResponse.success(toTemplateMap(template));
    }

    public ApiResponse<List<Map<String, Object>>> getTemplateVersions(Long templateId) {
        List<FormTemplateVersion> versions = versionRepository.findByTemplateIdOrderByVersionDesc(templateId);
        return ApiResponse.success(versions.stream().map(v -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", v.getId());
            map.put("templateId", v.getTemplateId());
            map.put("version", v.getVersion());
            map.put("changeLog", v.getChangeLog());
            map.put("createdAt", v.getCreatedAt());
            return map;
        }).toList());
    }

    public ApiResponse<Map<String, Object>> getTemplateVersion(Long templateId, Integer version) {
        List<FormTemplateVersion> versions = versionRepository.findByTemplateIdAndVersion(templateId, version);
        if (versions.isEmpty()) {
            throw new ResourceNotFoundException("版本不存在");
        }
        FormTemplateVersion v = versions.get(0);
        Map<String, Object> map = new HashMap<>();
        map.put("id", v.getId());
        map.put("templateId", v.getTemplateId());
        map.put("templateCode", v.getTemplateCode());
        map.put("templateName", v.getTemplateName());
        map.put("fields", v.getFields());
        map.put("version", v.getVersion());
        map.put("changeLog", v.getChangeLog());
        map.put("createdAt", v.getCreatedAt());
        return ApiResponse.success(map);
    }

    public ApiResponse<PageResponse<Map<String, Object>>> getFilingRecords(int page, int pageSize, String status, String createdBy) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<FilingRecord> recordPage;

        if (createdBy != null && !createdBy.isEmpty()) {
            recordPage = filingRepository.findByCreatedBy(createdBy, pageable);
        } else if (status != null && !status.isEmpty()) {
            recordPage = filingRepository.findByStatus(FilingRecord.FilingStatus.valueOf(status), pageable);
        } else {
            recordPage = filingRepository.findAll(pageable);
        }

        List<Map<String, Object>> items = recordPage.getContent().stream().map(this::toFilingRecordMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, recordPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createFilingRecord(FilingRecordCreateRequest request, String currentUserId) {
        FilingRecord record = new FilingRecord();
        record.setTemplateId(request.getTemplateId());
        record.setTemplateCode(request.getTemplateCode());
        record.setCustomerId(request.getCustomerId());
        record.setCustomerName(request.getCustomerName());
        if (request.getCustomerType() != null) record.setCustomerType(com.wzhoubank.entity.Customer.CustomerType.valueOf(request.getCustomerType()));
        record.setFormData(request.getFormData());
        record.setPrefillData(request.getPrefillData());
        record.setCreatedBy(currentUserId);
        record.setUpdatedBy(currentUserId);

        record = filingRepository.save(record);
        log.info("Filing record created: {}", record.getId());
        return ApiResponse.created(toFilingRecordMap(record));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateFilingRecord(Long id, FilingRecordCreateRequest request, String currentUserId) {
        FilingRecord record = filingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("建档记录不存在: " + id));

        if (record.getStatus() != FilingRecord.FilingStatus.draft) {
            throw new BusinessException("已提交的记录不可修改");
        }

        if (request.getFormData() != null) record.setFormData(request.getFormData());
        record.setUpdatedBy(currentUserId);

        record = filingRepository.save(record);
        return ApiResponse.success(toFilingRecordMap(record));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> submitFilingRecord(Long id, String currentUserId) {
        FilingRecord record = filingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("建档记录不存在: " + id));

        if (record.getStatus() != FilingRecord.FilingStatus.draft) {
            throw new BusinessException("只有草稿状态的记录可以提交");
        }

        record.setStatus(FilingRecord.FilingStatus.submitted);
        record.setSubmittedAt(LocalDateTime.now());
        record.setUpdatedBy(currentUserId);
        record = filingRepository.save(record);

        return ApiResponse.success(toFilingRecordMap(record));
    }

    private Map<String, Object> toTemplateMap(FormTemplate t) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", t.getId());
        map.put("code", t.getTemplateCode());
        map.put("name", t.getTemplateName());
        map.put("category", t.getCategory());
        map.put("description", t.getDescription());
        try {
            map.put("fields", objectMapper.readValue(t.getFields(), new TypeReference<List<Map<String, Object>>>() {}));
        } catch (Exception e) {
            map.put("fields", new ArrayList<>());
        }
        map.put("version", t.getVersion());
        map.put("status", t.getStatus());
        map.put("layout", t.getLayout() != null ? t.getLayout().name().replace("_col", "") : "single");
        try {
            map.put("prefillMapping", objectMapper.readValue(t.getPrefillMapping() != null ? t.getPrefillMapping() : "{}", new TypeReference<Map<String, String>>() {}));
        } catch (Exception e) {
            map.put("prefillMapping", new HashMap<>());
        }
        map.put("createdBy", t.getCreatedBy());
        map.put("createdAt", t.getCreatedAt());
        map.put("updatedAt", t.getUpdatedAt());
        return map;
    }

    private Map<String, Object> toFilingRecordMap(FilingRecord r) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", r.getId());
        map.put("templateId", r.getTemplateId());
        map.put("templateCode", r.getTemplateCode());
        map.put("templateName", r.getTemplateName());
        map.put("templateVersion", r.getTemplateVersion());
        map.put("customerId", r.getCustomerId());
        map.put("customerName", r.getCustomerName());
        map.put("customerType", r.getCustomerType());
        map.put("formData", r.getFormData());
        map.put("status", r.getStatus());
        map.put("submittedAt", r.getSubmittedAt());
        map.put("createdBy", r.getCreatedBy());
        map.put("createdAt", r.getCreatedAt());
        return map;
    }
}
