package com.wzhoubank.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wzhoubank.dto.request.CustomerCreateRequest;
import com.wzhoubank.dto.request.CustomerImportItem;
import com.wzhoubank.dto.request.CustomerImportRequest;
import com.wzhoubank.dto.request.CustomerProfileRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.CustomerImportResult;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.entity.Customer;
import com.wzhoubank.entity.CustomerProduct;
import com.wzhoubank.entity.CustomerTag;
import com.wzhoubank.entity.CustomerRelation;
import com.wzhoubank.entity.Visit;
import com.wzhoubank.exception.BusinessException;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerProductRepository productRepository;
    private final CustomerTagRepository tagRepository;
    private final CustomerRelationRepository relationRepository;
    private final VisitRepository visitRepository;
    private final ObjectMapper objectMapper;

    public ApiResponse<PageResponse<Map<String, Object>>> getCustomers(int page, int pageSize, String keyword, String customerType, String managerId) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Customer> customerPage;

        if (keyword != null && !keyword.isEmpty()) {
            customerPage = customerRepository.searchByKeyword(keyword, pageable);
        } else if (customerType != null && !customerType.isEmpty()) {
            customerPage = customerRepository.findByCustomerType(Customer.CustomerType.valueOf(customerType), pageable);
        } else if (managerId != null && !managerId.isEmpty()) {
            customerPage = customerRepository.findByManagerId(managerId, pageable);
        } else {
            customerPage = customerRepository.findAll(pageable);
        }

        List<Map<String, Object>> items = customerPage.getContent().stream().map(this::toCustomerMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, customerPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<Map<String, Object>> getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("客户不存在: " + id));
        Map<String, Object> map = toCustomerMap(customer);
        map.put("products", productRepository.findByCustomerId(id).stream().map(this::toProductMap).toList());
        map.put("tags", tagRepository.findByCustomerId(id).stream().map(this::toTagMap).toList());
        map.put("relations", relationRepository.findByCustomerId(id).stream().map(this::toRelationMap).toList());
        return ApiResponse.success(map);
    }

    public ApiResponse<PageResponse<Map<String, Object>>> getNearbyCustomers(int page, int pageSize, String keyword, String industry, String region, String sortBy, String sortOrder) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortOrder), sortBy != null && !sortBy.isEmpty() ? sortBy : "createdAt");
        Pageable pageable = PageRequest.of(page - 1, pageSize, sort);

        Page<Customer> customerPage = customerRepository.findNearbyCustomers(keyword, industry, region, pageable);
        List<Map<String, Object>> items = customerPage.getContent().stream().map(this::toCustomerMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, customerPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<List<String>> getIndustries() {
        return ApiResponse.success(customerRepository.findDistinctIndustries());
    }

    public ApiResponse<Map<String, Object>> identifyCustomer(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return ApiResponse.error(400, "请输入企业名称/统一社会信用代码/法人手机号", null);
        }

        List<Customer> matched = new ArrayList<>();
        List<Customer> allCustomers = customerRepository.findAll();

        for (Customer c : allCustomers) {
            boolean nameMatch = c.getCustomerName() != null && c.getCustomerName().contains(keyword);
            boolean codeMatch = c.getUnifiedCreditCode() != null && c.getUnifiedCreditCode().contains(keyword);
            boolean phoneMatch = c.getContactPhone() != null && c.getContactPhone().contains(keyword);

            if (nameMatch || codeMatch || phoneMatch) {
                matched.add(c);
            }
        }

        if (!matched.isEmpty()) {
            Customer exact = matched.get(0);
            Map<String, Object> result = new HashMap<>();
            result.put("found", true);
            result.put("message", "存量客户，无需建档");
            result.put("customer", toCustomerMap(exact));
            return ApiResponse.success(result);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("found", false);
        result.put("message", "新客户，一键建档");
        return ApiResponse.success(result);
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createProfile(CustomerProfileRequest request, String currentUserId) {
        String customerNo = "CUS" + System.currentTimeMillis();

        Customer customer = new Customer();
        customer.setCustomerNo(customerNo);
        customer.setCustomerName(request.getCustomerName());
        customer.setUnifiedCreditCode(request.getUnifiedCreditCode());
        customer.setLegalRepresentative(request.getLegalRepresentative());
        customer.setContactName(request.getContactName());
        customer.setContactPhone(request.getContactPhone());
        customer.setRegisteredAddress(request.getRegisteredAddress());
        customer.setBusinessAddress(request.getBusinessAddress());
        customer.setIndustry(request.getIndustry());

        if (request.getRegisteredLongitude() != null && !request.getRegisteredLongitude().isEmpty()) {
            customer.setRegisteredLongitude(new BigDecimal(request.getRegisteredLongitude()));
        }
        if (request.getRegisteredLatitude() != null && !request.getRegisteredLatitude().isEmpty()) {
            customer.setRegisteredLatitude(new BigDecimal(request.getRegisteredLatitude()));
        }
        if (request.getBusinessLongitude() != null && !request.getBusinessLongitude().isEmpty()) {
            customer.setBusinessLongitude(new BigDecimal(request.getBusinessLongitude()));
        }
        if (request.getBusinessLatitude() != null && !request.getBusinessLatitude().isEmpty()) {
            customer.setBusinessLatitude(new BigDecimal(request.getBusinessLatitude()));
        }

        customer.setEmployeeCount(request.getEmployeeCount());

        if (request.getTotalAssets() != null && !request.getTotalAssets().isEmpty()) {
            customer.setTotalAssets(new BigDecimal(request.getTotalAssets()));
        }
        if (request.getAnnualRevenue() != null && !request.getAnnualRevenue().isEmpty()) {
            customer.setAnnualRevenue(new BigDecimal(request.getAnnualRevenue()));
        }

        if (request.getLicensePhotos() != null && !request.getLicensePhotos().isEmpty()) {
            try {
                customer.setLicensePhotos(objectMapper.writeValueAsString(request.getLicensePhotos()));
            } catch (JsonProcessingException e) {
                log.warn("Failed to serialize licensePhotos: {}", e.getMessage());
            }
        }

        if (request.getSitePhotos() != null && !request.getSitePhotos().isEmpty()) {
            try {
                customer.setSitePhotos(objectMapper.writeValueAsString(request.getSitePhotos()));
            } catch (JsonProcessingException e) {
                log.warn("Failed to serialize sitePhotos: {}", e.getMessage());
            }
        }

        if (request.getCheckinLongitude() != null && !request.getCheckinLongitude().isEmpty()) {
            customer.setCheckinLongitude(new BigDecimal(request.getCheckinLongitude()));
        }
        if (request.getCheckinLatitude() != null && !request.getCheckinLatitude().isEmpty()) {
            customer.setCheckinLatitude(new BigDecimal(request.getCheckinLatitude()));
        }
        customer.setCheckinAddress(request.getCheckinAddress());
        customer.setCheckinTime(LocalDateTime.now());

        customer.setAddress(request.getBusinessAddress());
        if (request.getBusinessLongitude() != null && !request.getBusinessLongitude().isEmpty()) {
            customer.setLongitude(new BigDecimal(request.getBusinessLongitude()));
        }
        if (request.getBusinessLatitude() != null && !request.getBusinessLatitude().isEmpty()) {
            customer.setLatitude(new BigDecimal(request.getBusinessLatitude()));
        }

        customer.setManagerId(currentUserId);
        customer.setCreatedBy(currentUserId);
        customer.setUpdatedBy(currentUserId);
        customer.setCustomerType(Customer.CustomerType.external);
        customer.setStatus(Customer.CustomerStatus.potential);
        customer.setCustomerIntention(Customer.CustomerIntention.cultivating);
        customer.setProtectionEndDate(LocalDateTime.now().plusDays(30));

        customer = customerRepository.save(customer);
        log.info("Customer profiled: {}", customer.getCustomerNo());
        return ApiResponse.created(toCustomerMap(customer));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createCustomer(CustomerCreateRequest request, String currentUserId) {
        String customerNo = "CUS" + System.currentTimeMillis();

        Customer customer = new Customer();
        customer.setCustomerNo(customerNo);
        customer.setCustomerName(request.getCustomerName());
        if (request.getCustomerType() != null) customer.setCustomerType(Customer.CustomerType.valueOf(request.getCustomerType()));
        customer.setIndustry(request.getIndustry());
        customer.setAddress(request.getAddress());
        if (request.getLongitude() != null) customer.setLongitude(new BigDecimal(request.getLongitude()));
        if (request.getLatitude() != null) customer.setLatitude(new BigDecimal(request.getLatitude()));
        customer.setContactName(request.getContactName());
        customer.setContactPhone(request.getContactPhone());
        customer.setContactPosition(request.getContactPosition());
        customer.setManagerId(request.getManagerId());
        customer.setOrgId(request.getOrgId());
        customer.setCreatedBy(currentUserId);
        customer.setUpdatedBy(currentUserId);

        customer = customerRepository.save(customer);
        log.info("Customer created: {}", customer.getCustomerNo());
        return ApiResponse.created(toCustomerMap(customer));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateCustomer(Long id, CustomerCreateRequest request, String currentUserId) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("客户不存在: " + id));

        if (request.getCustomerName() != null) customer.setCustomerName(request.getCustomerName());
        if (request.getIndustry() != null) customer.setIndustry(request.getIndustry());
        if (request.getAddress() != null) customer.setAddress(request.getAddress());
        if (request.getLongitude() != null) customer.setLongitude(new BigDecimal(request.getLongitude()));
        if (request.getLatitude() != null) customer.setLatitude(new BigDecimal(request.getLatitude()));
        if (request.getContactName() != null) customer.setContactName(request.getContactName());
        if (request.getContactPhone() != null) customer.setContactPhone(request.getContactPhone());
        if (request.getContactPosition() != null) customer.setContactPosition(request.getContactPosition());
        customer.setUpdatedBy(currentUserId);

        customer = customerRepository.save(customer);
        return ApiResponse.success(toCustomerMap(customer));
    }

    @Transactional
    public ApiResponse<Void> deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("客户不存在: " + id));
        customer.setStatus(Customer.CustomerStatus.inactive);
        customerRepository.save(customer);
        return ApiResponse.success("删除成功", null);
    }

    public ApiResponse<List<Map<String, Object>>> getCustomerProducts(Long customerId) {
        return ApiResponse.success(productRepository.findByCustomerId(customerId).stream().map(this::toProductMap).toList());
    }

    public ApiResponse<List<Map<String, Object>>> getCustomerTags(Long customerId) {
        return ApiResponse.success(tagRepository.findByCustomerId(customerId).stream().map(this::toTagMap).toList());
    }

    @Transactional
    public ApiResponse<Map<String, Object>> addCustomerTag(Long customerId, String tagName, String tagColor, String currentUserId) {
        CustomerTag tag = new CustomerTag();
        tag.setCustomerId(customerId);
        tag.setTagName(tagName);
        tag.setTagColor(tagColor != null ? tagColor : "#1890ff");
        tag.setCreatedBy(currentUserId);
        tag = tagRepository.save(tag);
        return ApiResponse.created(toTagMap(tag));
    }

    @Transactional
    public ApiResponse<Void> removeCustomerTag(Long customerId, Long tagId) {
        tagRepository.deleteByIdAndCustomerId(tagId, customerId);
        return ApiResponse.success("标签删除成功", null);
    }

    public ApiResponse<List<Map<String, Object>>> getCustomerRelations(Long customerId) {
        return ApiResponse.success(relationRepository.findByCustomerId(customerId).stream().map(this::toRelationMap).toList());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> toCustomerMap(Customer c) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", c.getId());
        map.put("customerNo", c.getCustomerNo());
        map.put("customerName", c.getCustomerName());
        map.put("customerType", c.getCustomerType());
        map.put("unifiedCreditCode", c.getUnifiedCreditCode());
        map.put("legalRepresentative", c.getLegalRepresentative());
        map.put("industry", c.getIndustry());
        map.put("address", c.getAddress());
        map.put("longitude", c.getLongitude());
        map.put("latitude", c.getLatitude());
        map.put("registeredAddress", c.getRegisteredAddress());
        map.put("registeredLongitude", c.getRegisteredLongitude());
        map.put("registeredLatitude", c.getRegisteredLatitude());
        map.put("businessAddress", c.getBusinessAddress());
        map.put("businessLongitude", c.getBusinessLongitude());
        map.put("businessLatitude", c.getBusinessLatitude());
        map.put("contactName", c.getContactName());
        map.put("contactPhone", c.getContactPhone());
        map.put("contactPosition", c.getContactPosition());
        map.put("employeeCount", c.getEmployeeCount());
        map.put("totalAssets", c.getTotalAssets());
        map.put("annualRevenue", c.getAnnualRevenue());

        if (c.getLicensePhotos() != null && !c.getLicensePhotos().isEmpty()) {
            try {
                map.put("licensePhotos", objectMapper.readValue(c.getLicensePhotos(), List.class));
            } catch (JsonProcessingException e) {
                map.put("licensePhotos", Collections.emptyList());
            }
        } else {
            map.put("licensePhotos", Collections.emptyList());
        }

        if (c.getSitePhotos() != null && !c.getSitePhotos().isEmpty()) {
            try {
                map.put("sitePhotos", objectMapper.readValue(c.getSitePhotos(), List.class));
            } catch (JsonProcessingException e) {
                map.put("sitePhotos", Collections.emptyList());
            }
        } else {
            map.put("sitePhotos", Collections.emptyList());
        }

        map.put("checkinLongitude", c.getCheckinLongitude());
        map.put("checkinLatitude", c.getCheckinLatitude());
        map.put("checkinAddress", c.getCheckinAddress());
        map.put("checkinTime", c.getCheckinTime() != null ? c.getCheckinTime().toString() : null);
        map.put("managerId", c.getManagerId());
        map.put("orgId", c.getOrgId());
        map.put("status", c.getStatus());
        map.put("customerIntention", c.getCustomerIntention());
        map.put("protectionEndDate", c.getProtectionEndDate() != null ? c.getProtectionEndDate().toString() : null);
        map.put("createdAt", c.getCreatedAt());
        return map;
    }

    private Map<String, Object> toProductMap(CustomerProduct p) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getId());
        map.put("productId", p.getProductId());
        map.put("productName", p.getProductName());
        map.put("productType", p.getProductType());
        map.put("amount", p.getAmount());
        map.put("startDate", p.getStartDate());
        map.put("endDate", p.getEndDate());
        map.put("status", p.getStatus());
        return map;
    }

    private Map<String, Object> toTagMap(CustomerTag t) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", t.getId());
        map.put("tagName", t.getTagName());
        map.put("tagColor", t.getTagColor());
        map.put("createdBy", t.getCreatedBy());
        map.put("createdAt", t.getCreatedAt());
        return map;
    }

    private Map<String, Object> toRelationMap(CustomerRelation r) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", r.getId());
        map.put("customerId", r.getCustomerId());
        map.put("relatedCustomerId", r.getRelatedCustomerId());
        map.put("relationType", r.getRelationType());
        map.put("relationDesc", r.getRelationDesc());
        return map;
    }

    @Transactional
    public ApiResponse<CustomerImportResult> importCustomers(CustomerImportRequest request, String currentUserId) {
        List<CustomerImportItem> items = request.getItems();
        boolean skipOnError = Boolean.TRUE.equals(request.getSkipOnError());

        int successCount = 0;
        int failCount = 0;
        List<CustomerImportResult.ImportFailItem> failItems = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            CustomerImportItem item = items.get(i);
            try {
                validateImportItem(item);

                String customerNo = generateCustomerNo();

                Customer customer = new Customer();
                customer.setCustomerNo(customerNo);
                customer.setCustomerName(item.getCustomerName());

                if (item.getCustomerType() != null && !item.getCustomerType().isEmpty()) {
                    try {
                        customer.setCustomerType(Customer.CustomerType.valueOf(item.getCustomerType()));
                    } catch (IllegalArgumentException e) {
                        throw new BusinessException("无效的客户类型: " + item.getCustomerType());
                    }
                }

                customer.setIndustry(item.getIndustry());
                customer.setAddress(item.getAddress());

                if (item.getLongitude() != null && !item.getLongitude().isEmpty()) {
                    try {
                        customer.setLongitude(new BigDecimal(item.getLongitude()));
                    } catch (NumberFormatException e) {
                        throw new BusinessException("经度格式不正确: " + item.getLongitude());
                    }
                }

                if (item.getLatitude() != null && !item.getLatitude().isEmpty()) {
                    try {
                        customer.setLatitude(new BigDecimal(item.getLatitude()));
                    } catch (NumberFormatException e) {
                        throw new BusinessException("纬度格式不正确: " + item.getLatitude());
                    }
                }

                customer.setContactName(item.getContactName());
                customer.setContactPhone(item.getContactPhone());
                customer.setContactPosition(item.getContactPosition());
                customer.setManagerId(item.getManagerId());
                customer.setOrgId(item.getOrgId());
                customer.setCreatedBy(currentUserId);
                customer.setUpdatedBy(currentUserId);

                customerRepository.save(customer);
                successCount++;
                log.info("Customer imported: {}", customerNo);

            } catch (Exception e) {
                failCount++;
                failItems.add(CustomerImportResult.ImportFailItem.builder()
                        .rowIndex(i + 1)
                        .customerName(item.getCustomerName())
                        .reason(e.getMessage())
                        .build());

                if (!skipOnError) {
                    break;
                }
            }
        }

        CustomerImportResult result = CustomerImportResult.builder()
                .totalCount(items.size())
                .successCount(successCount)
                .failCount(failCount)
                .failItems(failItems)
                .build();

        if (failCount == items.size()) {
            return ApiResponse.error(500, "导入失败，所有数据均未成功导入", result);
        } else if (failCount > 0) {
            return ApiResponse.success("部分导入成功", result);
        } else {
            return ApiResponse.success("导入成功", result);
        }
    }

    private void validateImportItem(CustomerImportItem item) {
        List<String> errors = new ArrayList<>();

        if (item.getCustomerName() == null || item.getCustomerName().trim().isEmpty()) {
            errors.add("客户名称不能为空");
        } else if (item.getCustomerName().length() > 200) {
            errors.add("客户名称长度不能超过200个字符");
        }

        if (item.getIndustry() != null && item.getIndustry().length() > 100) {
            errors.add("行业长度不能超过100个字符");
        }

        if (item.getAddress() != null && item.getAddress().length() > 500) {
            errors.add("地址长度不能超过500个字符");
        }

        if (item.getContactName() != null && item.getContactName().length() > 100) {
            errors.add("联系人姓名长度不能超过100个字符");
        }

        if (item.getContactPhone() != null && !item.getContactPhone().isEmpty()) {
            if (!item.getContactPhone().matches("^1[3-9]\\d{9}$")) {
                errors.add("联系电话格式不正确");
            }
        }

        if (item.getContactPosition() != null && item.getContactPosition().length() > 100) {
            errors.add("联系人职位长度不能超过100个字符");
        }

        if (!errors.isEmpty()) {
            throw new BusinessException(String.join("; ", errors));
        }
    }

    private String generateCustomerNo() {
        return "CUS" + System.currentTimeMillis() + (int) (Math.random() * 1000);
    }

    /**
     * 获取客户360视图聚合数据
     */
    public ApiResponse<Map<String, Object>> getCustomerProfile(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("客户不存在"));

        Map<String, Object> result = new HashMap<>();
        // 基本信息
        result.put("basicInfo", toCustomerMap(customer));

        // 产品持有信息（仅行内客户有数据）
        List<CustomerProduct> products = productRepository.findByCustomerId(customerId);
        List<Map<String, Object>> productList = new ArrayList<>();
        if (products != null && !products.isEmpty()) {
            productList = products.stream().map(this::toProductMap).toList();
        }
        // 按产品类型排序
        List<String> typeOrder = Arrays.asList("loan", "deposit", "settlement", "guarantee", "wealth");
        productList.sort((a, b) -> {
            int idxA = typeOrder.indexOf(a.get("productType"));
            int idxB = typeOrder.indexOf(b.get("productType"));
            if (idxA == -1) idxA = 99;
            if (idxB == -1) idxB = 99;
            return Integer.compare(idxA, idxB);
        });
        result.put("productList", productList);

        // 产品汇总
        Map<String, Object> productSummary = new HashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        Map<String, BigDecimal> typeAmounts = new HashMap<>();
        for (CustomerProduct p : products) {
            if (p.getAmount() != null) {
                total = total.add(p.getAmount());
                typeAmounts.merge(p.getProductType().name(), p.getAmount(), BigDecimal::add);
            }
        }
        productSummary.put("total", total);
        productSummary.putAll(typeAmounts);
        result.put("productSummary", productSummary);

        // 拜访记录（最近10条）
        List<Visit> visits = visitRepository.findByCustomerIdOrderByVisitTimeDesc(customerId,
                PageRequest.of(0, 10));
        List<Map<String, Object>> visitList = visits.stream()
                .map(this::toVisitMap)
                .toList();
        result.put("visitList", visitList);

        return ApiResponse.success(result);
    }

    /**
     * 获取客户拜访记录列表（分页+筛选）
     */
    public ApiResponse<PageResponse<Map<String, Object>>> getCustomerVisits(
            Long customerId, int page, int pageSize,
            String status, String visitType, String startDate, String endDate) {

        // 校验客户是否存在
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("客户不存在");
        }

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "visitTime"));
        Page<Visit> visitPage;

        if (status != null || visitType != null || startDate != null || endDate != null) {
            Visit.VisitStatus visitStatus = null;
            Visit.VisitType vType = null;
            LocalDate sDate = null;
            LocalDate eDate = null;
            try {
                if (status != null && !status.isEmpty()) visitStatus = Visit.VisitStatus.valueOf(status);
                if (visitType != null && !visitType.isEmpty()) vType = Visit.VisitType.valueOf(visitType);
                if (startDate != null && !startDate.isEmpty()) sDate = LocalDate.parse(startDate);
                if (endDate != null && !endDate.isEmpty()) eDate = LocalDate.parse(endDate);
            } catch (IllegalArgumentException e) {
                throw new BusinessException("筛选参数格式不正确");
            }
            visitPage = visitRepository.findByCustomerIdWithFilters(customerId, visitStatus, vType,
                    sDate, eDate, pageable);
        } else {
            visitPage = visitRepository.findByCustomerId(customerId, pageable);
        }

        List<Map<String, Object>> items = visitPage.getContent().stream()
                .map(this::toVisitMap)
                .toList();

        PageResponse<Map<String, Object>> response = new PageResponse<>();
        response.setItems(items);
        response.setTotal(visitPage.getTotalElements());
        response.setPage(page);
        response.setPageSize(pageSize);
        response.setTotalPages(visitPage.getTotalPages());

        return ApiResponse.success(response);
    }

    private Map<String, Object> toVisitMap(Visit v) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", v.getId());
        map.put("visitNo", v.getVisitNo());
        map.put("customerId", v.getCustomerId());
        map.put("visitType", v.getVisitType() != null ? v.getVisitType().name() : null);
        map.put("content", v.getContent());
        map.put("audioUrl", v.getAudioUrl());
        map.put("audioDuration", v.getAudioDuration());
        map.put("status", v.getStatus() != null ? v.getStatus().name() : null);
        map.put("longitude", v.getLongitude());
        map.put("latitude", v.getLatitude());
        map.put("locationAccuracy", v.getLocationAccuracy());
        map.put("visitDate", v.getVisitDate() != null ? v.getVisitDate().toString() : null);
        map.put("visitTime", v.getVisitTime() != null ? v.getVisitTime().toString() : null);
        map.put("nextVisitDate", v.getNextVisitDate() != null ? v.getNextVisitDate().toString() : null);
        map.put("reminderNote", v.getReminderNote());
        map.put("reminderTime", v.getReminderTime() != null ? v.getReminderTime().toString() : null);
        map.put("createdAt", v.getCreatedAt());
        return map;
    }
}
