package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.OrgCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.entity.Organization;
import com.wzhoubank.entity.OrganizationType;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.OrganizationRepository;
import com.wzhoubank.repository.OrganizationTypeRepository;
import com.wzhoubank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrgService {

    private final OrganizationRepository orgRepository;
    private final OrganizationTypeRepository orgTypeRepository;
    private final UserRepository userRepository;

    public ApiResponse<List<Map<String, Object>>> getOrgs() {
        List<Organization> orgs = orgRepository.findByStatus(Organization.OrgStatus.active);
        return ApiResponse.success(orgs.stream().map(this::toOrgMap).toList());
    }

    public ApiResponse<List<Map<String, Object>>> getOrgTree() {
        List<Organization> allOrgs = orgRepository.findByStatus(Organization.OrgStatus.active);
        List<Map<String, Object>> tree = buildTree(allOrgs, null);
        return ApiResponse.success(tree);
    }

    public ApiResponse<List<Map<String, Object>>> getOrgTypes() {
        List<OrganizationType> types = orgTypeRepository.findByStatus(OrganizationType.OrgTypeStatus.active);
        return ApiResponse.success(types.stream().map(t -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", t.getId());
            map.put("typeCode", t.getTypeCode());
            map.put("typeName", t.getTypeName());
            map.put("minLevel", t.getMinLevel());
            map.put("maxLevel", t.getMaxLevel());
            map.put("allowedChildTypes", t.getAllowedChildTypes());
            map.put("sortOrder", t.getSortOrder());
            return map;
        }).toList());
    }

    public ApiResponse<Map<String, Object>> getOrgByOrgId(String orgId) {
        Organization org = orgRepository.findByOrgId(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("组织不存在: " + orgId));
        return ApiResponse.success(toOrgMap(org));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createOrg(OrgCreateRequest request, String currentUserId) {
        if (orgRepository.existsByOrgCode(request.getOrgCode())) {
            throw new BusinessException("组织编码已存在: " + request.getOrgCode());
        }

        Organization org = new Organization();
        org.setOrgId(request.getOrgId());
        org.setOrgCode(request.getOrgCode());
        org.setOrgName(request.getOrgName());
        org.setOrgType(request.getOrgType());
        org.setOrgLevel(request.getOrgLevel() != null ? request.getOrgLevel() : 1);
        org.setParentId(request.getParentId());
        org.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        org.setLeaderUserId(request.getLeaderUserId());
        org.setContactPhone(request.getContactPhone());
        org.setContactEmail(request.getContactEmail());
        org.setProvince(request.getProvince());
        org.setCity(request.getCity());
        org.setDistrict(request.getDistrict());
        org.setDetailAddress(request.getDetailAddress());
        if (request.getLongitude() != null) org.setLongitude(new BigDecimal(request.getLongitude()));
        if (request.getLatitude() != null) org.setLatitude(new BigDecimal(request.getLatitude()));
        if (request.getEstablishDate() != null) org.setEstablishDate(request.getEstablishDate());
        org.setIsVirtual(request.getIsVirtual() != null ? request.getIsVirtual() : false);
        org.setCreatedBy(currentUserId);
        org.setUpdatedBy(currentUserId);

        if (request.getParentId() != null) {
            var parentOpt = orgRepository.findById(request.getParentId());
            if (parentOpt.isPresent()) {
                Organization parent = parentOpt.get();
                org.setParentPath(parent.getParentPath() != null ? parent.getParentPath() + "/" + parent.getId() : String.valueOf(parent.getId()));
                org.setLevel(parent.getLevel() + 1);
            }
        }

        org = orgRepository.save(org);
        log.info("Organization created: {}", org.getOrgCode());
        return ApiResponse.created(toOrgMap(org));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateOrg(String orgId, OrgCreateRequest request, String currentUserId) {
        Organization org = orgRepository.findByOrgId(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("组织不存在: " + orgId));

        if (request.getOrgName() != null) org.setOrgName(request.getOrgName());
        if (request.getOrgType() != null) org.setOrgType(request.getOrgType());
        if (request.getLeaderUserId() != null) org.setLeaderUserId(request.getLeaderUserId());
        if (request.getContactPhone() != null) org.setContactPhone(request.getContactPhone());
        if (request.getContactEmail() != null) org.setContactEmail(request.getContactEmail());
        if (request.getProvince() != null) org.setProvince(request.getProvince());
        if (request.getCity() != null) org.setCity(request.getCity());
        if (request.getDistrict() != null) org.setDistrict(request.getDistrict());
        if (request.getDetailAddress() != null) org.setDetailAddress(request.getDetailAddress());
        if (request.getLongitude() != null) org.setLongitude(new BigDecimal(request.getLongitude()));
        if (request.getLatitude() != null) org.setLatitude(new BigDecimal(request.getLatitude()));
        if (request.getEstablishDate() != null) org.setEstablishDate(request.getEstablishDate());
        if (request.getSortOrder() != null) org.setSortOrder(request.getSortOrder());
        org.setUpdatedBy(currentUserId);

        org = orgRepository.save(org);
        return ApiResponse.success(toOrgMap(org));
    }

    @Transactional
    public ApiResponse<Void> deleteOrg(String orgId, String currentUserId) {
        Organization org = orgRepository.findByOrgId(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("组织不存在: " + orgId));

        List<Organization> children = orgRepository.findByParentId(org.getId());
        if (!children.isEmpty()) {
            org.setStatus(Organization.OrgStatus.abolished);
            org.setUpdatedBy(currentUserId);
            orgRepository.save(org);
            return ApiResponse.success("组织已废止（存在子组织）", null);
        }

        org.setStatus(Organization.OrgStatus.abolished);
        org.setUpdatedBy(currentUserId);
        orgRepository.save(org);
        return ApiResponse.success("删除成功", null);
    }

    private List<Map<String, Object>> buildTree(List<Organization> orgs, Long parentId) {
        return orgs.stream()
                .filter(o -> Objects.equals(o.getParentId(), parentId))
                .sorted(Comparator.comparing((Organization o) -> !"department".equals(o.getOrgType())).thenComparingInt(Organization::getSortOrder))
                .map(o -> {
                    Map<String, Object> map = toOrgMap(o);
                    map.put("children", buildTree(orgs, o.getId()));
                    return map;
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> toOrgMap(Organization org) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", org.getId());
        map.put("orgId", org.getOrgId());
        map.put("orgCode", org.getOrgCode());
        map.put("orgName", org.getOrgName());
        map.put("orgType", org.getOrgType());
        map.put("orgLevel", org.getOrgLevel());
        map.put("parentId", org.getParentId());
        map.put("parentPath", org.getParentPath());
        map.put("level", org.getLevel());
        map.put("sortOrder", org.getSortOrder());
        map.put("leaderUserId", org.getLeaderUserId());
        map.put("contactPhone", org.getContactPhone());
        map.put("contactEmail", org.getContactEmail());
        map.put("province", org.getProvince());
        map.put("city", org.getCity());
        map.put("district", org.getDistrict());
        map.put("detailAddress", org.getDetailAddress());
        map.put("longitude", org.getLongitude());
        map.put("latitude", org.getLatitude());
        map.put("establishDate", org.getEstablishDate());
        map.put("isVirtual", org.getIsVirtual());
        map.put("status", org.getStatus());
        map.put("createdAt", org.getCreatedAt());
        return map;
    }
}
