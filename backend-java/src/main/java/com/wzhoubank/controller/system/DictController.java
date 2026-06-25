package com.wzhoubank.controller.system;

import com.wzhoubank.dto.request.DictDataCreateRequest;
import com.wzhoubank.dto.request.DictTypeCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.service.impl.DictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/dictionaries")
@RequiredArgsConstructor
@Tag(name = "字典管理", description = "数据字典CRUD操作")
public class DictController {

    private final DictService dictService;

    @GetMapping("/types")
    @Operation(summary = "获取字典类型列表")
    public ApiResponse<List<Map<String, Object>>> getDictTypes() {
        return dictService.getDictTypes();
    }

    @PostMapping("/types")
    @Operation(summary = "创建字典类型")
    public ApiResponse<Map<String, Object>> createDictType(@Valid @RequestBody DictTypeCreateRequest request) {
        return dictService.createDictType(request);
    }

    @GetMapping("/{dictTypeCode}")
    @Operation(summary = "获取字典数据列表")
    public ApiResponse<List<Map<String, Object>>> getDictData(@PathVariable String dictTypeCode) {
        return dictService.getDictData(dictTypeCode);
    }

    @GetMapping("/{dictTypeCode}/{dictCode}")
    @Operation(summary = "获取单条字典数据")
    public ApiResponse<Map<String, Object>> getDictDataByCode(@PathVariable String dictTypeCode, @PathVariable String dictCode) {
        return dictService.getDictDataByCode(dictTypeCode, dictCode);
    }

    @PostMapping("/{dictTypeCode}")
    @Operation(summary = "创建字典数据")
    public ApiResponse<Map<String, Object>> createDictData(@PathVariable String dictTypeCode, @Valid @RequestBody DictDataCreateRequest request) {
        return dictService.createDictData(dictTypeCode, request);
    }

    @PutMapping("/{dictTypeCode}/{dictCode}")
    @Operation(summary = "更新字典数据")
    public ApiResponse<Map<String, Object>> updateDictData(@PathVariable String dictTypeCode, @PathVariable String dictCode, @Valid @RequestBody DictDataCreateRequest request) {
        return dictService.updateDictData(dictTypeCode, dictCode, request);
    }

    @DeleteMapping("/{dictTypeCode}/{dictCode}")
    @Operation(summary = "删除字典数据")
    public ApiResponse<Void> deleteDictData(@PathVariable String dictTypeCode, @PathVariable String dictCode) {
        return dictService.deleteDictData(dictTypeCode, dictCode);
    }

    @DeleteMapping("/types/{dictTypeCode}")
    @Operation(summary = "删除字典类型")
    public ApiResponse<Void> deleteDictType(@PathVariable String dictTypeCode) {
        return dictService.deleteDictType(dictTypeCode);
    }

    @GetMapping("/{dictTypeCode}/export")
    @Operation(summary = "导出字典数据")
    public ApiResponse<List<Map<String, Object>>> exportDictData(@PathVariable String dictTypeCode) {
        return dictService.getDictData(dictTypeCode);
    }
}
