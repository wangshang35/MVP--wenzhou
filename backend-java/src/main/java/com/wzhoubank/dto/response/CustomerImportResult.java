package com.wzhoubank.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerImportResult {

    private int totalCount;

    private int successCount;

    private int failCount;

    @Builder.Default
    private List<ImportFailItem> failItems = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImportFailItem {
        private int rowIndex;
        private String customerName;
        private String reason;
    }
}
