package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.DictDataCreateRequest;
import com.wzhoubank.dto.request.DictTypeCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.entity.DictionaryData;
import com.wzhoubank.entity.DictionaryType;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.DictionaryDataRepository;
import com.wzhoubank.repository.DictionaryTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DictService {

    private final DictionaryTypeRepository dictTypeRepository;
    private final DictionaryDataRepository dictDataRepository;

    public ApiResponse<List<Map<String, Object>>> getDictTypes() {
        List<DictionaryType> types = dictTypeRepository.findByStatus(DictionaryType.DictTypeStatus.active);
        return ApiResponse.success(types.stream().map(t -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", t.getId());
            map.put("dictTypeCode", t.getDictTypeCode());
            map.put("dictTypeName", t.getDictTypeName());
            map.put("isTree", t.getIsTree());
            map.put("codePrefix", t.getCodePrefix());
            map.put("codeLength", t.getCodeLength());
            map.put("description", t.getDescription());
            map.put("status", t.getStatus());
            return map;
        }).toList());
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createDictType(DictTypeCreateRequest request) {
        if (dictTypeRepository.existsByDictTypeCode(request.getDictTypeCode())) {
            throw new BusinessException("字典类型编码已存在: " + request.getDictTypeCode());
        }

        DictionaryType type = new DictionaryType();
        type.setDictTypeCode(request.getDictTypeCode());
        type.setDictTypeName(request.getDictTypeName());
        type.setIsTree(request.getIsTree() != null ? request.getIsTree() : false);
        type.setParentTypeId(request.getParentTypeId());
        type.setCodePrefix(request.getCodePrefix());
        type.setCodeLength(request.getCodeLength() != null ? request.getCodeLength() : 4);
        type.setDescription(request.getDescription());

        type = dictTypeRepository.save(type);
        log.info("Dict type created: {}", type.getDictTypeCode());
        return ApiResponse.created(Map.of("dictTypeCode", type.getDictTypeCode(), "dictTypeName", type.getDictTypeName()));
    }

    public ApiResponse<List<Map<String, Object>>> getDictData(String dictTypeCode) {
        List<DictionaryData> dataList = dictDataRepository.findByDictTypeCode(dictTypeCode);
        DictionaryType type = dictTypeRepository.findByDictTypeCode(dictTypeCode).orElse(null);

        if (type != null && type.getIsTree()) {
            List<Map<String, Object>> tree = buildDictTree(dataList, null);
            return ApiResponse.success(tree);
        }

        return ApiResponse.success(dataList.stream().map(this::toDictDataMap).toList());
    }

    public ApiResponse<Map<String, Object>> getDictDataByCode(String dictTypeCode, String dictCode) {
        DictionaryData data = dictDataRepository.findByDictTypeCodeAndDictCode(dictTypeCode, dictCode)
                .orElseThrow(() -> new ResourceNotFoundException("字典数据不存在"));
        return ApiResponse.success(toDictDataMap(data));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createDictData(String dictTypeCode, DictDataCreateRequest request) {
        if (dictDataRepository.existsByDictTypeCodeAndDictCode(dictTypeCode, request.getDictCode())) {
            throw new BusinessException("字典编码已存在: " + request.getDictCode());
        }

        DictionaryData data = new DictionaryData();
        data.setDictTypeCode(dictTypeCode);
        data.setDictCode(request.getDictCode());
        data.setDictValue(request.getDictValue());
        data.setParentDictCode(request.getParentDictCode());
        data.setLevel(request.getLevel() != null ? request.getLevel() : 1);
        data.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        data.setIsDefault(request.getIsDefault() != null ? request.getIsDefault() : false);
        data.setAttributes(request.getAttributes());

        data = dictDataRepository.save(data);
        log.info("Dict data created: {}/{}", dictTypeCode, request.getDictCode());
        return ApiResponse.created(toDictDataMap(data));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateDictData(String dictTypeCode, String dictCode, DictDataCreateRequest request) {
        DictionaryData data = dictDataRepository.findByDictTypeCodeAndDictCode(dictTypeCode, dictCode)
                .orElseThrow(() -> new ResourceNotFoundException("字典数据不存在"));

        if (request.getDictValue() != null) data.setDictValue(request.getDictValue());
        if (request.getSortOrder() != null) data.setSortOrder(request.getSortOrder());
        if (request.getIsDefault() != null) data.setIsDefault(request.getIsDefault());
        if (request.getAttributes() != null) data.setAttributes(request.getAttributes());

        data = dictDataRepository.save(data);
        return ApiResponse.success(toDictDataMap(data));
    }

    @Transactional
    public ApiResponse<Void> deleteDictData(String dictTypeCode, String dictCode) {
        DictionaryData data = dictDataRepository.findByDictTypeCodeAndDictCode(dictTypeCode, dictCode)
                .orElseThrow(() -> new ResourceNotFoundException("字典数据不存在"));
        data.setStatus(DictionaryData.DictDataStatus.inactive);
        dictDataRepository.save(data);
        return ApiResponse.success("删除成功", null);
    }

    @Transactional
    public ApiResponse<Void> deleteDictType(String dictTypeCode) {
        DictionaryType type = dictTypeRepository.findByDictTypeCode(dictTypeCode)
                .orElseThrow(() -> new ResourceNotFoundException("字典类型不存在"));
        List<DictionaryData> dataList = dictDataRepository.findByDictTypeCode(dictTypeCode);
        dataList.forEach(d -> d.setStatus(DictionaryData.DictDataStatus.inactive));
        dictDataRepository.saveAll(dataList);
        type.setStatus(DictionaryType.DictTypeStatus.inactive);
        dictTypeRepository.save(type);
        return ApiResponse.success("删除成功", null);
    }

    private List<Map<String, Object>> buildDictTree(List<DictionaryData> dataList, String parentDictCode) {
        return dataList.stream()
                .filter(d -> Objects.equals(d.getParentDictCode(), parentDictCode))
                .sorted(Comparator.comparingInt(DictionaryData::getSortOrder))
                .map(d -> {
                    Map<String, Object> map = toDictDataMap(d);
                    map.put("children", buildDictTree(dataList, d.getDictCode()));
                    return map;
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> toDictDataMap(DictionaryData data) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", data.getId());
        map.put("dictTypeCode", data.getDictTypeCode());
        map.put("dictCode", data.getDictCode());
        map.put("dictValue", data.getDictValue());
        map.put("parentDictCode", data.getParentDictCode());
        map.put("level", data.getLevel());
        map.put("sortOrder", data.getSortOrder());
        map.put("isDefault", data.getIsDefault());
        map.put("status", data.getStatus());
        map.put("attributes", data.getAttributes());
        return map;
    }
}
