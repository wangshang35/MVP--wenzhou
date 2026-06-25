package com.wzhoubank.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wzhoubank.dto.request.VisitCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.entity.Customer;
import com.wzhoubank.entity.Visit;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.CustomerRepository;
import com.wzhoubank.repository.VisitRepository;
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
public class VisitService {

    private final VisitRepository visitRepository;
    private final CustomerRepository customerRepository;
    private final ObjectMapper objectMapper;

    private String mapStatusToFrontend(Visit.VisitStatus status) {
        if (status == null) return "pending";
        return switch (status) {
            case intention -> "pending";
            case follow_up -> "in_progress";
            case completed -> "completed";
            case cancelled -> "cancelled";
        };
    }

    private Visit.VisitStatus mapStatusFromFrontend(String status) {
        if (status == null) return Visit.VisitStatus.intention;
        return switch (status) {
            case "pending" -> Visit.VisitStatus.intention;
            case "in_progress" -> Visit.VisitStatus.follow_up;
            case "completed" -> Visit.VisitStatus.completed;
            case "cancelled" -> Visit.VisitStatus.cancelled;
            case "intention" -> Visit.VisitStatus.intention;
            case "follow_up" -> Visit.VisitStatus.follow_up;
            default -> Visit.VisitStatus.intention;
        };
    }

    private String mapVisitMethodToFrontend(Visit.VisitMethod method) {
        if (method == null) return "onsite";
        return method.name();
    }

    private Visit.VisitMethod mapVisitMethodFromFrontend(String method) {
        if (method == null || method.isEmpty()) return Visit.VisitMethod.onsite;
        try {
            return Visit.VisitMethod.valueOf(method);
        } catch (IllegalArgumentException e) {
            return Visit.VisitMethod.onsite;
        }
    }

    private String mapVisitGoalToFrontend(Visit.VisitGoal goal) {
        if (goal == null) return "marketing";
        return goal.name();
    }

    private Visit.VisitGoal mapVisitGoalFromFrontend(String goal) {
        if (goal == null || goal.isEmpty()) return Visit.VisitGoal.marketing;
        try {
            return Visit.VisitGoal.valueOf(goal);
        } catch (IllegalArgumentException e) {
            return Visit.VisitGoal.marketing;
        }
    }

    private String mapIntentionToFrontend(Customer.CustomerIntention intention) {
        if (intention == null) return "cultivating";
        return switch (intention) {
            case strong -> "strong";
            case cultivating -> "cultivating";
            case none -> "none";
            case lost -> "lost";
        };
    }

    private Customer.CustomerIntention mapIntentionFromFrontend(String intention) {
        if (intention == null || intention.isEmpty()) return Customer.CustomerIntention.cultivating;
        try {
            return Customer.CustomerIntention.valueOf(intention);
        } catch (IllegalArgumentException e) {
            return Customer.CustomerIntention.cultivating;
        }
    }

    public ApiResponse<PageResponse<Map<String, Object>>> getVisits(int page, int pageSize, String managerId, Long customerId) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Visit> visitPage;

        if (managerId != null && !managerId.isEmpty()) {
            visitPage = visitRepository.findByManagerId(managerId, pageable);
        } else if (customerId != null) {
            visitPage = visitRepository.findByCustomerId(customerId, pageable);
        } else {
            visitPage = visitRepository.findAll(pageable);
        }

        List<Map<String, Object>> items = visitPage.getContent().stream().map(this::toVisitMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, visitPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<Map<String, Object>> getVisitById(Long id) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("拜访记录不存在: " + id));
        return ApiResponse.success(toVisitMap(visit));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createVisit(VisitCreateRequest request) {
        String visitNo = "VIS" + System.currentTimeMillis();

        Visit visit = new Visit();
        visit.setVisitNo(visitNo);

        if (request.getCustomerId() != null && !request.getCustomerId().isEmpty()) {
            visit.setCustomerId(Long.valueOf(request.getCustomerId()));
        } else if (request.getCustomerName() != null && !request.getCustomerName().isEmpty()) {
            Optional<Customer> customerOpt = customerRepository.findAll().stream()
                    .filter(c -> request.getCustomerName().equals(c.getCustomerName()))
                    .findFirst();
            if (customerOpt.isPresent()) {
                visit.setCustomerId(customerOpt.get().getId());
            } else {
                visit.setCustomerId(0L);
            }
        }

        String managerId = request.getManagerId();
        if ((managerId == null || managerId.isEmpty()) && visit.getCustomerId() != null && visit.getCustomerId() > 0) {
            try {
                Optional<Customer> customerOpt = customerRepository.findById(visit.getCustomerId());
                if (customerOpt.isPresent() && customerOpt.get().getManagerId() != null) {
                    managerId = customerOpt.get().getManagerId();
                }
            } catch (Exception ignored) {}
        }
        if (managerId == null || managerId.isEmpty()) {
            managerId = "unknown";
        }
        visit.setManagerId(managerId);

        if (request.getVisitMethod() != null && !request.getVisitMethod().isEmpty()) {
            visit.setVisitMethod(mapVisitMethodFromFrontend(request.getVisitMethod()));
        }

        if (request.getVisitGoal() != null && !request.getVisitGoal().isEmpty()) {
            visit.setVisitGoal(mapVisitGoalFromFrontend(request.getVisitGoal()));
        }

        if (request.getVisitType() != null && !request.getVisitType().isEmpty()) {
            visit.setVisitType(Visit.VisitType.valueOf(request.getVisitType()));
        }

        visit.setContent(request.getContent());

        if (request.getCustomerIntention() != null && !request.getCustomerIntention().isEmpty()) {
            visit.setCustomerIntention(mapIntentionFromFrontend(request.getCustomerIntention()));
        }

        visit.setAddress(request.getAddress());

        if (request.getLongitude() != null && !request.getLongitude().isEmpty()) {
            visit.setLongitude(new BigDecimal(request.getLongitude()));
        }
        if (request.getLatitude() != null && !request.getLatitude().isEmpty()) {
            visit.setLatitude(new BigDecimal(request.getLatitude()));
        }
        if (request.getLocationAccuracy() != null && !request.getLocationAccuracy().isEmpty()) {
            visit.setLocationAccuracy(new BigDecimal(request.getLocationAccuracy()));
        }

        if (request.getPhotos() != null && !request.getPhotos().isEmpty()) {
            try {
                visit.setPhotos(objectMapper.writeValueAsString(request.getPhotos()));
            } catch (JsonProcessingException e) {
                log.warn("Failed to serialize photos: {}", e.getMessage());
            }
        }

        visit.setAudioUrl(request.getAudioUrl());
        visit.setAudioDuration(request.getAudioDuration());

        if (request.getStatus() != null && !request.getStatus().isEmpty()) {
            visit.setStatus(mapStatusFromFrontend(request.getStatus()));
        }

        if (request.getVisitDate() != null && !request.getVisitDate().isEmpty()) {
            try {
                if (request.getVisitDate().contains("T")) {
                    LocalDateTime ldt = LocalDateTime.parse(request.getVisitDate());
                    visit.setVisitDate(ldt.toLocalDate());
                    visit.setVisitTime(ldt);
                } else if (request.getVisitDate().contains(" ")) {
                    LocalDateTime ldt = LocalDateTime.parse(request.getVisitDate().replace(" ", "T"));
                    visit.setVisitDate(ldt.toLocalDate());
                    visit.setVisitTime(ldt);
                } else {
                    visit.setVisitDate(LocalDate.parse(request.getVisitDate()));
                }
            } catch (Exception e) {
                log.warn("Failed to parse visitDate: {}", request.getVisitDate());
            }
        }
        if (request.getNextVisitDate() != null && !request.getNextVisitDate().isEmpty()) {
            try {
                String nextDate = request.getNextVisitDate();
                if (nextDate.contains("T")) nextDate = nextDate.substring(0, 10);
                else if (nextDate.contains(" ")) nextDate = nextDate.substring(0, 10);
                visit.setNextVisitDate(LocalDate.parse(nextDate));
            } catch (Exception e) {
                log.warn("Failed to parse nextVisitDate: {}", request.getNextVisitDate());
            }
        }

        visit.setReminderNote(request.getReminderNote());

        if (request.getReminderTime() != null && !request.getReminderTime().isEmpty()) {
            visit.setReminderTime(LocalDateTime.parse(request.getReminderTime()));
        }

        visit = visitRepository.save(visit);

        final Visit savedVisit = visit;
        if (savedVisit.getCustomerId() != null && savedVisit.getCustomerId() > 0 && savedVisit.getCustomerIntention() != null) {
            try {
                customerRepository.findById(savedVisit.getCustomerId()).ifPresent(customer -> {
                    customer.setCustomerIntention(savedVisit.getCustomerIntention());
                    customer.setLastVisitDate(savedVisit.getVisitTime() != null ? savedVisit.getVisitTime() : LocalDateTime.now());
                    customer.setLastStatusUpdateDate(LocalDateTime.now());
                    customerRepository.save(customer);
                });
            } catch (Exception e) {
                log.warn("Failed to update customer intention: {}", e.getMessage());
            }
        }

        log.info("Visit created: {}", savedVisit.getVisitNo());
        return ApiResponse.created(toVisitMap(savedVisit));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateVisit(Long id, VisitCreateRequest request) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("拜访记录不存在: " + id));

        if (request.getContent() != null) visit.setContent(request.getContent());

        if (request.getStatus() != null && !request.getStatus().isEmpty()) {
            visit.setStatus(mapStatusFromFrontend(request.getStatus()));
        }

        if (request.getVisitMethod() != null && !request.getVisitMethod().isEmpty()) {
            visit.setVisitMethod(mapVisitMethodFromFrontend(request.getVisitMethod()));
        }

        if (request.getVisitGoal() != null && !request.getVisitGoal().isEmpty()) {
            visit.setVisitGoal(mapVisitGoalFromFrontend(request.getVisitGoal()));
        }

        if (request.getCustomerIntention() != null && !request.getCustomerIntention().isEmpty()) {
            visit.setCustomerIntention(mapIntentionFromFrontend(request.getCustomerIntention()));
        }

        if (request.getAddress() != null) visit.setAddress(request.getAddress());

        if (request.getLongitude() != null && !request.getLongitude().isEmpty()) {
            visit.setLongitude(new BigDecimal(request.getLongitude()));
        }
        if (request.getLatitude() != null && !request.getLatitude().isEmpty()) {
            visit.setLatitude(new BigDecimal(request.getLatitude()));
        }

        if (request.getPhotos() != null) {
            try {
                visit.setPhotos(objectMapper.writeValueAsString(request.getPhotos()));
            } catch (JsonProcessingException e) {
                log.warn("Failed to serialize photos: {}", e.getMessage());
            }
        }

        if (request.getAudioUrl() != null) visit.setAudioUrl(request.getAudioUrl());

        if (request.getReminderNote() != null) visit.setReminderNote(request.getReminderNote());

        if (request.getVisitDate() != null && !request.getVisitDate().isEmpty()) {
            try {
                if (request.getVisitDate().contains("T")) {
                    LocalDateTime ldt = LocalDateTime.parse(request.getVisitDate());
                    visit.setVisitDate(ldt.toLocalDate());
                    visit.setVisitTime(ldt);
                } else if (request.getVisitDate().contains(" ")) {
                    LocalDateTime ldt = LocalDateTime.parse(request.getVisitDate().replace(" ", "T"));
                    visit.setVisitDate(ldt.toLocalDate());
                    visit.setVisitTime(ldt);
                } else {
                    visit.setVisitDate(LocalDate.parse(request.getVisitDate()));
                }
            } catch (Exception e) {
                log.warn("Failed to parse visitDate: {}", request.getVisitDate());
            }
        }
        if (request.getNextVisitDate() != null && !request.getNextVisitDate().isEmpty()) {
            try {
                String nextDate = request.getNextVisitDate();
                if (nextDate.contains("T")) nextDate = nextDate.substring(0, 10);
                else if (nextDate.contains(" ")) nextDate = nextDate.substring(0, 10);
                visit.setNextVisitDate(LocalDate.parse(nextDate));
            } catch (Exception e) {
                log.warn("Failed to parse nextVisitDate: {}", request.getNextVisitDate());
            }
        }

        visit = visitRepository.save(visit);

        final Visit updatedVisit = visit;
        if (updatedVisit.getCustomerId() != null && updatedVisit.getCustomerId() > 0 && updatedVisit.getCustomerIntention() != null) {
            try {
                customerRepository.findById(updatedVisit.getCustomerId()).ifPresent(customer -> {
                    customer.setCustomerIntention(updatedVisit.getCustomerIntention());
                    customer.setLastVisitDate(updatedVisit.getVisitTime() != null ? updatedVisit.getVisitTime() : LocalDateTime.now());
                    customer.setLastStatusUpdateDate(LocalDateTime.now());
                    customerRepository.save(customer);
                });
            } catch (Exception e) {
                log.warn("Failed to update customer intention: {}", e.getMessage());
            }
        }

        return ApiResponse.success(toVisitMap(updatedVisit));
    }

    @Transactional
    public ApiResponse<Void> deleteVisit(Long id) {
        visitRepository.deleteById(id);
        return ApiResponse.success("删除成功", null);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> toVisitMap(Visit v) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", v.getId());
        map.put("visitNo", v.getVisitNo());
        map.put("customerId", v.getCustomerId());
        map.put("managerId", v.getManagerId());
        map.put("visitMethod", mapVisitMethodToFrontend(v.getVisitMethod()));
        map.put("visitGoal", mapVisitGoalToFrontend(v.getVisitGoal()));
        map.put("visitType", v.getVisitType() != null ? v.getVisitType().name() : null);
        map.put("content", v.getContent());
        map.put("customerIntention", mapIntentionToFrontend(v.getCustomerIntention()));
        map.put("address", v.getAddress());
        map.put("longitude", v.getLongitude());
        map.put("latitude", v.getLatitude());
        map.put("locationAccuracy", v.getLocationAccuracy());

        if (v.getPhotos() != null && !v.getPhotos().isEmpty()) {
            try {
                map.put("photos", objectMapper.readValue(v.getPhotos(), List.class));
            } catch (JsonProcessingException e) {
                map.put("photos", Collections.emptyList());
            }
        } else {
            map.put("photos", Collections.emptyList());
        }

        map.put("audioUrl", v.getAudioUrl());
        map.put("audioDuration", v.getAudioDuration());
        map.put("status", mapStatusToFrontend(v.getStatus()));

        String visitDateStr = null;
        if (v.getVisitTime() != null) {
            visitDateStr = v.getVisitTime().toString();
        } else if (v.getVisitDate() != null) {
            visitDateStr = v.getVisitDate().toString() + "T09:00:00";
        }
        map.put("visitDate", visitDateStr);
        map.put("nextVisitDate", v.getNextVisitDate() != null ? v.getNextVisitDate().toString() : null);
        map.put("reminderNote", v.getReminderNote());
        map.put("reminderTime", v.getReminderTime() != null ? v.getReminderTime().toString() : null);
        map.put("createdAt", v.getCreatedAt() != null ? v.getCreatedAt().toString() : null);

        String customerName = "";
        String contactPhone = "";
        String contactName = "";
        String industry = "";
        String customerType = "external";

        if (v.getCustomerId() != null && v.getCustomerId() > 0) {
            try {
                Optional<Customer> customerOpt = customerRepository.findById(v.getCustomerId());
                if (customerOpt.isPresent()) {
                    Customer customer = customerOpt.get();
                    customerName = customer.getCustomerName() != null ? customer.getCustomerName() : "";
                    contactPhone = customer.getContactPhone() != null ? customer.getContactPhone() : "";
                    contactName = customer.getContactName() != null ? customer.getContactName() : "";
                    industry = customer.getIndustry() != null ? customer.getIndustry() : "";
                    customerType = customer.getCustomerType() != null ? customer.getCustomerType().name() : "external";
                }
            } catch (Exception e) {
                log.warn("Failed to load customer info for visit {}: {}", v.getId(), e.getMessage());
            }
        }

        map.put("customerName", customerName);
        map.put("contactPhone", contactPhone);
        map.put("contactName", contactName);
        map.put("industry", industry);
        map.put("customerType", customerType);

        return map;
    }
}
