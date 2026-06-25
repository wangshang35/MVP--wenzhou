package com.wzhoubank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "biz_customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_no", nullable = false, unique = true, length = 50)
    private String customerNo;

    @Column(name = "customer_name", nullable = false, length = 200)
    private String customerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", length = 15)
    private CustomerType customerType = CustomerType.external;

    @Column(name = "unified_credit_code", length = 50)
    private String unifiedCreditCode;

    @Column(name = "legal_representative", length = 100)
    private String legalRepresentative;

    @Column(name = "industry", length = 100)
    private String industry;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "registered_address", length = 500)
    private String registeredAddress;

    @Column(name = "registered_longitude", precision = 10, scale = 7)
    private BigDecimal registeredLongitude;

    @Column(name = "registered_latitude", precision = 10, scale = 7)
    private BigDecimal registeredLatitude;

    @Column(name = "business_address", length = 500)
    private String businessAddress;

    @Column(name = "business_longitude", precision = 10, scale = 7)
    private BigDecimal businessLongitude;

    @Column(name = "business_latitude", precision = 10, scale = 7)
    private BigDecimal businessLatitude;

    @Column(name = "contact_name", length = 100)
    private String contactName;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "contact_position", length = 100)
    private String contactPosition;

    @Column(name = "employee_count")
    private Integer employeeCount;

    @Column(name = "total_assets", precision = 15, scale = 2)
    private BigDecimal totalAssets;

    @Column(name = "annual_revenue", precision = 15, scale = 2)
    private BigDecimal annualRevenue;

    @Column(name = "license_photos", length = 2000)
    private String licensePhotos;

    @Column(name = "site_photos", length = 2000)
    private String sitePhotos;

    @Column(name = "checkin_longitude", precision = 10, scale = 7)
    private BigDecimal checkinLongitude;

    @Column(name = "checkin_latitude", precision = 10, scale = 7)
    private BigDecimal checkinLatitude;

    @Column(name = "checkin_address", length = 500)
    private String checkinAddress;

    @Column(name = "checkin_time")
    private LocalDateTime checkinTime;

    @Column(name = "manager_id", length = 50)
    private String managerId;

    @Column(name = "org_id", length = 50)
    private String orgId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private CustomerStatus status = CustomerStatus.potential;

    @Enumerated(EnumType.STRING)
    @Column(name = "customer_intention", length = 20)
    private CustomerIntention customerIntention;

    @Column(name = "pool_entry_date")
    private LocalDateTime poolEntryDate;

    @Column(name = "return_reason", length = 500)
    private String returnReason;

    @Column(name = "protection_end_date")
    private LocalDateTime protectionEndDate;

    @Column(name = "cooling_end_date")
    private LocalDateTime coolingEndDate;

    @Column(name = "last_visit_date")
    private LocalDateTime lastVisitDate;

    @Column(name = "last_status_update_date")
    private LocalDateTime lastStatusUpdateDate;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum CustomerType { bank, external }
    public enum CustomerStatus { potential, active, inactive }
    public enum CustomerIntention { strong, cultivating, none, lost }
}
