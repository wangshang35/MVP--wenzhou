package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.ParameterCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.entity.ParameterCategory;
import com.wzhoubank.entity.ParameterHistory;
import com.wzhoubank.entity.SystemParameter;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.ParameterCategoryRepository;
import com.wzhoubank.repository.ParameterHistoryRepository;
import com.wzhoubank.repository.SystemParameterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParameterService {

    private final SystemParameterRepository paramRepository;
    private final ParameterCategoryRepository categoryRepository;
    private final ParameterHistoryRepository historyRepository;

    public ApiResponse<List<Map<String, Object>>> getParamCategories() {
        List<ParameterCategory> categories = categoryRepository.findByStatus(ParameterCategory.CategoryStatus.active);
        return ApiResponse.success(categories.stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("categoryCode", c.getCategoryCode());
            map.put("categoryName", c.getCategoryName());
            map.put("parentId", c.getParentId());
            map.put("level", c.getLevel());
            map.put("sortOrder", c.getSortOrder());
            map.put("description", c.getDescription());
            return map;
        }).toList());
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createParamCategory(String categoryCode, String categoryName, String description, String currentUserId) {
        ParameterCategory category = new ParameterCategory();
        category.setCategoryCode(categoryCode);
        category.setCategoryName(categoryName);
        category.setDescription(description);
        category = categoryRepository.save(category);
        return ApiResponse.created(Map.of("id", category.getId(), "categoryCode", category.getCategoryCode(), "categoryName", category.getCategoryName()));
    }

    public ApiResponse<PageResponse<Map<String, Object>>> getParameters(int page, int pageSize, String category) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<SystemParameter> paramPage;

        if (category != null && !category.isEmpty()) {
            paramPage = paramRepository.findByParamCategory(category, pageable);
        } else {
            paramPage = paramRepository.findAll(pageable);
        }

        List<Map<String, Object>> items = paramPage.getContent().stream().map(this::toParamMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, paramPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<Map<String, Object>> getParameterByCode(String paramCode) {
        SystemParameter param = paramRepository.findByParamCode(paramCode)
                .orElseThrow(() -> new ResourceNotFoundException("参数不存在: " + paramCode));
        return ApiResponse.success(toParamMap(param));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createParameter(ParameterCreateRequest request, String currentUserId) {
        if (paramRepository.existsByParamCode(request.getParamCode())) {
            throw new BusinessException("参数编码已存在: " + request.getParamCode());
        }

        SystemParameter param = new SystemParameter();
        param.setParamCode(request.getParamCode());
        param.setParamName(request.getParamName());
        param.setParamValue(request.getParamValue());
        if (request.getParamType() != null) param.setParamType(SystemParameter.ParamType.valueOf(request.getParamType()));
        param.setParamCategory(request.getParamCategory());
        param.setDefaultValue(request.getDefaultValue());
        param.setIsSecret(request.getIsSecret() != null ? request.getIsSecret() : false);
        param.setIsSystem(request.getIsSystem() != null ? request.getIsSystem() : false);
        param.setValidValues(request.getValidValues());
        param.setCreatedBy(currentUserId);
        param.setUpdatedBy(currentUserId);

        param = paramRepository.save(param);
        log.info("Parameter created: {}", param.getParamCode());
        return ApiResponse.created(toParamMap(param));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateParameter(String paramCode, ParameterCreateRequest request, String currentUserId) {
        SystemParameter param = paramRepository.findByParamCode(paramCode)
                .orElseThrow(() -> new ResourceNotFoundException("参数不存在: " + paramCode));

        ParameterHistory history = new ParameterHistory();
        history.setParamId(param.getId());
        history.setVersion(param.getVersion());
        history.setOldValue(param.getParamValue());
        history.setNewValue(request.getParamValue());
        history.setChangedBy(currentUserId);
        historyRepository.save(history);

        if (request.getParamValue() != null) param.setParamValue(request.getParamValue());
        if (request.getParamName() != null) param.setParamName(request.getParamName());
        param.setVersion(param.getVersion() + 1);
        param.setUpdatedBy(currentUserId);

        param = paramRepository.save(param);
        return ApiResponse.success(toParamMap(param));
    }

    @Transactional
    public ApiResponse<Void> deleteParameter(String paramCode, String currentUserId) {
        SystemParameter param = paramRepository.findByParamCode(paramCode)
                .orElseThrow(() -> new ResourceNotFoundException("参数不存在: " + paramCode));

        if (param.getIsSystem()) {
            throw new BusinessException("系统参数不可删除");
        }

        param.setStatus(SystemParameter.ParamStatus.inactive);
        param.setUpdatedBy(currentUserId);
        paramRepository.save(param);
        return ApiResponse.success("删除成功", null);
    }

    public ApiResponse<List<Map<String, Object>>> getParameterHistory(String paramCode) {
        SystemParameter param = paramRepository.findByParamCode(paramCode)
                .orElseThrow(() -> new ResourceNotFoundException("参数不存在: " + paramCode));
        List<ParameterHistory> histories = historyRepository.findByParamIdOrderByVersionDesc(param.getId());
        return ApiResponse.success(histories.stream().map(h -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", h.getId());
            map.put("version", h.getVersion());
            map.put("oldValue", h.getOldValue());
            map.put("newValue", h.getNewValue());
            map.put("changedBy", h.getChangedBy());
            map.put("changedAt", h.getChangedAt());
            map.put("changeReason", h.getChangeReason());
            return map;
        }).toList());
    }

    @Transactional
    public ApiResponse<Void> rollbackParameter(String paramCode, Integer version, String currentUserId) {
        SystemParameter param = paramRepository.findByParamCode(paramCode)
                .orElseThrow(() -> new ResourceNotFoundException("参数不存在: " + paramCode));

        List<ParameterHistory> histories = historyRepository.findByParamIdOrderByVersionDesc(param.getId());
        histories.stream()
                .filter(h -> h.getVersion().equals(version))
                .findFirst()
                .ifPresent(h -> {
                    ParameterHistory newHistory = new ParameterHistory();
                    newHistory.setParamId(param.getId());
                    newHistory.setVersion(param.getVersion());
                    newHistory.setOldValue(param.getParamValue());
                    newHistory.setNewValue(h.getOldValue());
                    newHistory.setChangedBy(currentUserId);
                    newHistory.setChangeReason("回滚到版本 " + version);
                    historyRepository.save(newHistory);

                    param.setParamValue(h.getOldValue());
                    param.setVersion(param.getVersion() + 1);
                    param.setUpdatedBy(currentUserId);
                    paramRepository.save(param);
                });

        return ApiResponse.success("回滚成功", null);
    }

    private Map<String, Object> toParamMap(SystemParameter param) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", param.getId());
        map.put("paramCode", param.getParamCode());
        map.put("paramName", param.getParamName());
        map.put("paramValue", param.getIsSecret() ? "******" : param.getParamValue());
        map.put("paramType", param.getParamType());
        map.put("paramCategory", param.getParamCategory());
        map.put("defaultValue", param.getDefaultValue());
        map.put("isSecret", param.getIsSecret());
        map.put("isSystem", param.getIsSystem());
        map.put("version", param.getVersion());
        map.put("status", param.getStatus());
        map.put("createdAt", param.getCreatedAt());
        map.put("updatedAt", param.getUpdatedAt());
        return map;
    }
}
