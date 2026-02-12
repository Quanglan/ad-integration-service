package com.adminportal.integration.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WorkflowBodyDTO(

        @NotNull(message = "error.input.blank") // idMatrix là kiểu Long
        Long idMatrix,

        @NotBlank(message = "error.input.blank") // Bắt buộc
        String paymentId,

        @NotBlank(message = "error.input.blank") // Bắt buộc
        String action,

        @NotBlank(message = "error.input.blank") // Bắt buộc
        String enterpriseId,

        String accountNumber, // Không bắt buộc

        @NotBlank(message = "error.input.blank") // Bắt buộc
        String groupService,

        @NotBlank(message = "error.input.blank") // Bắt buộc
        String serviceCode,

        @NotBlank(message = "error.input.blank") // Bắt buộc
        String currency,

        @NotBlank(message = "error.input.blank") // Bắt buộc
        String amount,

        String remark // Không bắt buộc
) {}
