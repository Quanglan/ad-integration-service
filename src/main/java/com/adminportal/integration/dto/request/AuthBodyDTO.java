package com.adminportal.integration.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AuthBodyDTO(

        @NotBlank(message = "error.input.blank")
        String refreshToken,

        @NotBlank(message = "error.input.blank")
        String clientIp,

        @NotBlank(message = "error.input.blank")
        String originApp
) {}
