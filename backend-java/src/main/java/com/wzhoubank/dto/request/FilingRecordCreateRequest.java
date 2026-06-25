package com.wzhoubank.dto.request;

import lombok.Data;

@Data
public class FilingRecordCreateRequest {
    private Long templateId;
    private String templateCode;
    private Long customerId;
    private String customerName;
    private String customerType;
    private String formData;
    private String prefillData;
}
