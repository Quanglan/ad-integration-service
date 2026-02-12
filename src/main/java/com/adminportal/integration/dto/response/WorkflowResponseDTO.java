package com.adminportal.integration.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record WorkflowResponseDTO(
        Integer status,
        BigDecimal duration,
        String path,
        String responseTime,
        String clientTime,
        String clientMessageId,
        WorkflowData data
) {
    public record WorkflowData(
            String paymentId,
            String statusCode,
            String statusDesc,
            List<Approver> nextUsersApprover,
            BigDecimal valueExchangeRate, // Tỷ giá quy đổi
            BigDecimal exchangeRateSell,  // Tỷ giá bán
            Boolean endWorkflow,
            String roleName
    ) {
    }

    public record Approver(
            BigDecimal idMatrix, // ID Matrix
            String username,
            String fullName,
            String roleName
    ) {
    }
}
