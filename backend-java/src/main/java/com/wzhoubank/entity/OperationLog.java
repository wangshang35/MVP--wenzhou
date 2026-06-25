package com.wzhoubank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sys_operation_logs")
public class OperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trace_id", length = 50)
    private String traceId;

    @Column(name = "user_id", length = 50)
    private String userId;

    @Column(name = "user_name", length = 100)
    private String userName;

    @Column(name = "org_id", length = 50)
    private String orgId;

    @Column(name = "org_name", length = 200)
    private String orgName;

    @Column(name = "session_id", length = 100)
    private String sessionId;

    @Column(name = "request_id", length = 100)
    private String requestId;

    @Column(name = "operation_type", length = 30)
    private String operationType;

    @Column(name = "operation_module", length = 50)
    private String operationModule;

    @Column(name = "operation_desc", length = 500)
    private String operationDesc;

    @Column(name = "request_method", length = 10)
    private String requestMethod;

    @Column(name = "request_url", length = 500)
    private String requestUrl;

    @Column(name = "request_params", columnDefinition = "TEXT")
    private String requestParams;

    @Column(name = "request_body", columnDefinition = "TEXT")
    private String requestBody;

    @Column(name = "response_code", length = 10)
    private String responseCode;

    @Column(name = "response_message", length = 500)
    private String responseMessage;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_status", length = 15)
    private OperationStatus operationStatus = OperationStatus.success;

    @Column(name = "error_code", length = 50)
    private String errorCode;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "client_ip", length = 50)
    private String clientIp;

    @Column(name = "client_device", length = 200)
    private String clientDevice;

    @Column(name = "client_browser", length = 200)
    private String clientBrowser;

    @Column(name = "client_os", length = 100)
    private String clientOs;

    @Column(name = "server_host", length = 100)
    private String serverHost;

    @Column(name = "execution_time")
    private Integer executionTime;

    @Column(name = "business_key", length = 100)
    private String businessKey;

    @Column(name = "before_data", columnDefinition = "JSON")
    private String beforeData;

    @Column(name = "after_data", columnDefinition = "JSON")
    private String afterData;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum OperationStatus { success, failure, partial }
}
